use serde::{Deserialize, Serialize};
use std::{fs, path::{Path, PathBuf}};

pub const MODULES: usize = 9;
pub const ELEMENTS: usize = 3;

#[derive(Serialize, Deserialize, Clone, Copy)]
pub struct Pos { pub x: i32, pub y: i32 }

#[derive(Serialize, Deserialize, Clone)]
#[serde(default)]
pub struct Config {
    /// fullbright, sprint, no_hurtcam, fps, cps, zoom, freelook, keystrokes, time
    pub enabled: [bool; MODULES],
    /// fps, cps, keystrokes
    pub positions: [Pos; ELEMENTS],
    pub time_of_day: i32,
    pub opacity: i32,
    pub zoom_factor: f32,
}

impl Default for Config {
    fn default() -> Self {
        Self {
            enabled: [true, true, true, true, true, true, true, true, false],
            positions: [Pos { x: 4, y: 4 }, Pos { x: 4, y: 22 }, Pos { x: 4, y: 40 }],
            time_of_day: 6000,
            opacity: 160,
            zoom_factor: 4.0,
        }
    }
}

impl Config {
    pub fn load(path: &Path) -> Self {
        let Ok(text) = fs::read_to_string(path) else { return Self::default() };
        match serde_json::from_str::<Config>(&text) {
            Ok(mut c) => {
                c.opacity = c.opacity.clamp(40, 255);
                c.zoom_factor = c.zoom_factor.clamp(1.5, 10.0);
                c
            }
            Err(e) => {
                eprintln!("[Teaga] config invalido ({e}), guardando copia .bak");
                let _ = fs::copy(path, path.with_extension("json.bak"));
                Self::default()
            }
        }
    }

    /// Escrita atomica: grava em .tmp e renomeia.
    pub fn save(&self, path: &PathBuf) {
        let tmp = path.with_extension("json.tmp");
        let result = serde_json::to_string_pretty(self)
            .map_err(std::io::Error::other)
            .and_then(|json| fs::write(&tmp, json))
            .and_then(|_| fs::rename(&tmp, path));
        if let Err(e) = result {
            eprintln!("[Teaga] falha ao salvar config: {e}");
        }
    }
}
