//! Void Renderer's isolated Android Vulkan capability probe.
//!
//! This crate deliberately does not hook or replace Minecraft's current OpenGL path.
//! The first milestone verifies that the Android Vulkan loader and physical-device
//! enumeration work on ARM64 before any rendering or compatibility work begins.

use ash::vk;
use std::ffi::CString;
use std::os::raw::c_char;
use std::ptr;

const API_VERSION: u32 = 1;

/// ABI version for the small C interface consumed by the future JNI bridge.
#[no_mangle]
pub extern "C" fn void_renderer_abi_version() -> u32 {
    API_VERSION
}

/// Writes a diagnostic Vulkan probe result into `out`.
///
/// Returns the number of bytes written (excluding NUL), or a negative error code:
/// -1 = invalid output buffer, -2 = Vulkan loader/instance failure,
/// -3 = physical-device enumeration failure.
#[no_mangle]
pub unsafe extern "C" fn void_renderer_probe(out: *mut c_char, capacity: usize) -> i32 {
    if out.is_null() || capacity == 0 {
        return -1;
    }

    let message = match probe_vulkan() {
        Ok(value) => value,
        Err(error) => format!("Vulkan unavailable: {error}"),
    };

    let encoded = CString::new(message.replace('\0', " ")).unwrap_or_else(|_| {
        CString::new("Vulkan probe returned invalid text").expect("static string")
    });
    let bytes = encoded.as_bytes_with_nul();
    let count = bytes.len().min(capacity);
    ptr::copy_nonoverlapping(bytes.as_ptr(), out.cast::<u8>(), count);
    *out.add(count - 1) = 0;

    if encoded.to_bytes().starts_with(b"Vulkan unavailable: ") {
        -2
    } else {
        (count - 1) as i32
    }
}

fn probe_vulkan() -> Result<String, String> {
    // ash loads Android's system Vulkan loader dynamically; no vendor driver is bundled.
    let entry = unsafe { ash::Entry::load() }.map_err(|error| error.to_string())?;
    let app_name = CString::new("Void Launcher").expect("static app name");
    let engine_name = CString::new("Void Renderer").expect("static engine name");
    let app_info = vk::ApplicationInfo::default()
        .application_name(&app_name)
        .application_version(vk::make_api_version(0, 0, 1, 0))
        .engine_name(&engine_name)
        .engine_version(vk::make_api_version(0, 0, 1, 0))
        .api_version(vk::API_VERSION_1_0);
    let create_info = vk::InstanceCreateInfo::default().application_info(&app_info);
    let instance = unsafe { entry.create_instance(&create_info, None) }
        .map_err(|error| format!("vkCreateInstance: {error:?}"))?;

    let result = unsafe { instance.enumerate_physical_devices() };
    let devices = match result {
        Ok(devices) => devices,
        Err(error) => {
            unsafe { instance.destroy_instance(None) };
            return Err(format!("vkEnumeratePhysicalDevices: {error:?}"));
        }
    };

    let mut lines = vec![format!(
        "Vulkan loader available; {} physical device(s) detected.",
        devices.len()
    )];
    for (index, device) in devices.iter().enumerate() {
        let properties = unsafe { instance.get_physical_device_properties(*device) };
        let name = unsafe { std::ffi::CStr::from_ptr(properties.device_name.as_ptr()) }
            .to_string_lossy();
        let kind = match properties.device_type {
            vk::PhysicalDeviceType::INTEGRATED_GPU => "integrated GPU",
            vk::PhysicalDeviceType::DISCRETE_GPU => "discrete GPU",
            vk::PhysicalDeviceType::VIRTUAL_GPU => "virtual GPU",
            vk::PhysicalDeviceType::CPU => "CPU",
            _ => "other",
        };
        let api = properties.api_version;
        lines.push(format!(
            "{}: {} ({}, Vulkan {}.{}.{})",
            index,
            name,
            kind,
            vk::api_version_major(api),
            vk::api_version_minor(api),
            vk::api_version_patch(api)
        ));
    }

    unsafe { instance.destroy_instance(None) };
    Ok(lines.join("\n"))
}
