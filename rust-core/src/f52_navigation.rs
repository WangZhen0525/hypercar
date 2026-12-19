//! Per-session experiment. Do not change media ownership, calls, or mixed audio.
pub(crate) fn enabled(request: bool, profile: &str, carwith: bool, independent: bool, codec: &str) -> bool {
    request && profile == "bmw_id85" && carwith && independent && codec == "pcm"
}

pub(crate) fn receiver_duck(experiment: bool, phone_owns: bool, phone_idle: bool) -> bool {
    phone_idle && (experiment || !phone_owns)
}

/// Route announcements are independent from the auxiliary navigation audio lease.
#[derive(Clone, Copy, PartialEq, Eq, Debug, Default)]
pub(crate) enum RoutePolicy {
    #[default]
    Standard,
    Full,
    AudioOnly,
}

impl RoutePolicy {
    pub(crate) fn for_session(profile: &str, carwith: bool, full: bool, audio_only: bool) -> Self {
        match (profile, carwith, full, audio_only) {
            ("bmw_id85", true, true, false) => Self::Full,
            ("bmw_id85", true, false, true) => Self::AudioOnly,
            _ => Self::Standard,
        }
    }
}

pub(crate) fn feedback_timeout(full: bool, retry_timeout: bool) -> std::time::Duration {
    std::time::Duration::from_secs(if full && retry_timeout { 5 } else { 3 })
}

#[test]
fn extends_only_full_navigation_timeout_retry() {
    for (full, retry, seconds) in [(false,false,3), (false,true,3), (true,false,3), (true,true,5)] {
        assert_eq!(feedback_timeout(full, retry).as_secs(), seconds);
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn routes_keep_old_defaults_and_only_change_bmw_carwith() {
        use RoutePolicy::*;
        assert_eq!(RoutePolicy::for_session("bmw_id85", true, false, false), Standard);
        assert_eq!(RoutePolicy::for_session("bmw_id85", true, true, false), Full);
        assert_eq!(RoutePolicy::for_session("bmw_id85", true, false, true), AudioOnly);
        assert_eq!(RoutePolicy::for_session("bmw_id85", true, true, true), Standard);
        assert_eq!(RoutePolicy::for_session("bmw_id85", false, false, true), Standard);
        assert_eq!(RoutePolicy::for_session("bmw_id9", true, false, true), Standard);
    }

    #[test]
    fn experiment_is_opt_in_and_limited_to_bmw_carwith_explicit_pcm() {
        assert!(enabled(true, "bmw_id85", true, true, "pcm"));
        assert!(!enabled(false, "bmw_id85", true, true, "pcm"));
        assert!(!enabled(true, "bmw_id6", true, true, "pcm"));
        assert!(!enabled(true, "bmw_id85", false, true, "pcm"));
        assert!(!enabled(true, "bmw_id85", true, false, "pcm"));
        assert!(!enabled(true, "bmw_id85", true, true, "auto"));
    }

    #[test]
    fn only_delegate_during_idle_phone_state() {
        for experiment in [false, true] {
            for owner in [false, true] {
                assert!(!receiver_duck(experiment, owner, false));
                assert_eq!(receiver_duck(experiment, owner, true), experiment || !owner);
            }
        }
    }
}
