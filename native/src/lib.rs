mod config;
mod modules;

use config::{Config, ELEMENTS, MODULES};
use jni::objects::{JClass, JIntArray, JString};
use jni::sys::{jboolean, jfloat, jint};
use jni::JNIEnv;
use modules::{Cps, Zoom};
use std::{path::PathBuf, sync::{Mutex, MutexGuard, OnceLock}, time::Instant};

struct State { cfg: Config, path: PathBuf, lmb: Cps, rmb: Cps, zoom: Zoom }

static STATE: OnceLock<Mutex<State>> = OnceLock::new();

fn state() -> Option<MutexGuard<'static, State>> {
    STATE.get().map(|m| m.lock().unwrap_or_else(|e| e.into_inner()))
}

#[no_mangle]
pub extern "system" fn Java_com_teaga_client_TeagaNative_init(mut env: JNIEnv, _: JClass, path: JString) {
    let Ok(path) = env.get_string(&path) else { return };
    let path = PathBuf::from(String::from(path));
    let cfg = Config::load(&path);
    cfg.save(&path);
    let _ = STATE.set(Mutex::new(State {
        cfg, path, lmb: Cps::default(), rmb: Cps::default(), zoom: Zoom::new(),
    }));
}

/// Layout: [mascara, lmb, rmb, x0, y0, x1, y1, x2, y2, hora, opacidade]
#[no_mangle]
pub extern "system" fn Java_com_teaga_client_TeagaNative_snapshot(env: JNIEnv, _: JClass, out: JIntArray) {
    let Some(mut s) = state() else { return };
    let now = Instant::now();
    let mut data = [0i32; 11];
    for i in 0..MODULES {
        if s.cfg.enabled[i] { data[0] |= 1 << i; }
    }
    data[1] = s.lmb.count(now);
    data[2] = s.rmb.count(now);
    for (i, p) in s.cfg.positions.iter().enumerate() {
        data[3 + i * 2] = p.x;
        data[4 + i * 2] = p.y;
    }
    data[9] = s.cfg.time_of_day;
    data[10] = s.cfg.opacity;
    let _ = env.set_int_array_region(&out, 0, &data);
}

#[no_mangle]
pub extern "system" fn Java_com_teaga_client_TeagaNative_click(_: JNIEnv, _: JClass, button: jint) {
    let Some(mut s) = state() else { return };
    let now = Instant::now();
    match button {
        0 => s.lmb.click(now),
        1 => s.rmb.click(now),
        _ => {}
    }
}

#[no_mangle]
pub extern "system" fn Java_com_teaga_client_TeagaNative_toggle(_: JNIEnv, _: JClass, id: jint) {
    let Some(mut s) = state() else { return };
    if let Some(v) = s.cfg.enabled.get_mut(id as usize) { *v = !*v; }
    s.cfg.save(&s.path);
}

#[no_mangle]
pub extern "system" fn Java_com_teaga_client_TeagaNative_cycleTime(_: JNIEnv, _: JClass) {
    let Some(mut s) = state() else { return };
    s.cfg.time_of_day = match s.cfg.time_of_day {
        6000 => 12500,  // por do sol
        12500 => 18000, // noite
        _ => 6000,      // dia
    };
    s.cfg.save(&s.path);
}

#[no_mangle]
pub extern "system" fn Java_com_teaga_client_TeagaNative_cycleOpacity(_: JNIEnv, _: JClass) {
    let Some(mut s) = state() else { return };
    s.cfg.opacity = if s.cfg.opacity >= 240 { 80 } else { s.cfg.opacity + 40 };
    s.cfg.save(&s.path);
}

/// Move um elemento mantendo-o dentro da tela. Nao grava em disco (chamado durante o arraste).
#[no_mangle]
pub extern "system" fn Java_com_teaga_client_TeagaNative_move(
    _: JNIEnv, _: JClass, id: jint, x: jint, y: jint, max_x: jint, max_y: jint,
) {
    let Some(mut s) = state() else { return };
    if (id as usize) < ELEMENTS {
        let p = &mut s.cfg.positions[id as usize];
        p.x = x.clamp(0, max_x.max(0));
        p.y = y.clamp(0, max_y.max(0));
    }
}

#[no_mangle]
pub extern "system" fn Java_com_teaga_client_TeagaNative_save(_: JNIEnv, _: JClass) {
    if let Some(s) = state() { s.cfg.save(&s.path); }
}

#[no_mangle]
pub extern "system" fn Java_com_teaga_client_TeagaNative_zoom(_: JNIEnv, _: JClass, active: jboolean) -> jfloat {
    let Some(mut s) = state() else { return 1.0 };
    let factor = s.cfg.zoom_factor;
    let on = active != 0 && s.cfg.enabled[5];
    s.zoom.update(on, factor)
}
