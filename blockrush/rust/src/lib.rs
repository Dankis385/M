use jni::{JNIEnv, objects::{JClass,JByteArray}, sys::jstring};
use sha2::{Digest,Sha256};
fn digest(bytes: &[u8]) -> String { format!("{:x}", Sha256::digest(bytes)) }
#[no_mangle]
pub extern "system" fn Java_net_kdt_pojavlaunch_BlockRushActivity_sha256(mut env: JNIEnv, _: JClass, bytes: JByteArray) -> jstring {
    let output = env.convert_byte_array(bytes).and_then(|b| env.new_string(digest(&b)));
    match output { Ok(s) => s.into_raw(), Err(_) => { let _ = env.throw_new("java/io/IOException", "Native hash failed"); std::ptr::null_mut() } }
}
#[cfg(test)]
mod tests {
    #[test] fn known_vector() { assert_eq!(super::digest(b"abc"), "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"); }
}
