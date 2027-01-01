use std::{collections::VecDeque, time::{Duration, Instant}};

/// Janela deslizante de 1 segundo.
#[derive(Default)]
pub struct Cps(VecDeque<Instant>);

impl Cps {
    pub fn click(&mut self, now: Instant) {
        self.prune(now);
        self.0.push_back(now);
    }
    pub fn count(&mut self, now: Instant) -> i32 {
        self.prune(now);
        self.0.len() as i32
    }
    fn prune(&mut self, now: Instant) {
        while self.0.front().is_some_and(|t| now.duration_since(*t) >= Duration::from_secs(1)) {
            self.0.pop_front();
        }
    }
}

/// Zoom suave, independente do FPS.
pub struct Zoom { current: f32, last: Instant }

impl Zoom {
    pub fn new() -> Self { Self { current: 1.0, last: Instant::now() } }

    /// Retorna o multiplicador a aplicar no FOV.
    pub fn update(&mut self, active: bool, factor: f32) -> f32 {
        let now = Instant::now();
        let dt = now.duration_since(self.last).as_secs_f32().min(0.1);
        self.last = now;
        let target = if active { 1.0 / factor } else { 1.0 };
        self.current += (target - self.current) * (1.0 - (-18.0 * dt).exp());
        self.current
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn cps_expira_apos_um_segundo() {
        let t = Instant::now();
        let mut cps = Cps::default();
        cps.click(t);
        cps.click(t + Duration::from_millis(500));
        assert_eq!(cps.count(t + Duration::from_millis(900)), 2);
        assert_eq!(cps.count(t + Duration::from_millis(1200)), 1);
    }
}
