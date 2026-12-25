# FORMA risk register

**Status:** Initial working register; owners and ratings require review by the brothers.  
**Last reconciled:** 2026-12-25

Likelihood and impact are provisional engineering assessments, not measured incident probabilities. Reassess when implementation or exposure changes.

| Risk ID | Risk / cause → event → effect | Category | Likelihood | Impact | Mitigation / contingency | Owner / status | Residual risk |
| --- | --- | --- | --- | --- | --- | --- | --- |
| RISK-0001 | Complex or malformed user documents exploit parser/rendering behavior → app crash, resource exhaustion or data exposure | Security / reliability | Medium | High | Treat files as untrusted; bound size, dimensions, pages, recursion and processing time; use regression corpus; isolate engines; update dependencies | Engineering; open | Parser vulnerabilities remain possible |
| RISK-0002 | SAF permission revoked or provider unavailable → user cannot reopen a recent file | Reliability / usability | Medium | Medium | Persist only needed URI grants; classify permission failures; provide reselection and non-destructive recovery; test multiple providers | Engineering; mitigation partly implemented | OEM/provider-specific behavior |
| RISK-0003 | Save/export interrupted or provider reports failure → output truncated or user work lost | Data integrity | Medium | High | Safe-save/atomic strategy where supported; preserve source and pending draft; verify writes; test cancellation, low storage and process death | Engineering; mitigation partly implemented | Provider semantics vary |
| RISK-0004 | Oversized PDF/image → excessive allocation or process termination | Reliability / availability | Medium | High | Bound render edge/pixel count, downsample images, cap inputs and test extreme aspect ratios; monitor device behavior without logging private content | Engineering; PDF bounds in PR #16 | Framework parser memory remains outside bitmap cap |
| RISK-0005 | Third-party dependency vulnerability or licence incompatibility → security exposure or distribution restriction | Security / legal | Medium | High | Lock and verify dependencies; inventory direct/transitive components, licences and advisories; review notices and update cadence | Engineering; open | Requires continuous maintenance |
| RISK-0006 | Unintended network transfer of document content → privacy breach | Privacy | Low (current offline scope) | High | No silent upload; no cloud fallback; explicit disclosure and user action for any future cloud processing; inspect network behavior before release | Product/engineering; control baseline defined | Future integrations can change threat surface |
| RISK-0007 | Incomplete physical-device coverage → OEM, OS or provider defect reaches users | Compatibility / reliability | Medium | Medium | Execute documented acceptance suite on Galaxy A33 and A07; record OS/build/provider/app SHA; add devices based on support claims | Team; open | Two devices do not represent all Android variants |
| RISK-0008 | Open PR workflow deviates from official branch policy → duplicated changes or unclear review boundary | Configuration / governance | Medium | Medium | Every PR must target main and branch from latest approved main; sequence dependent work; recreate PR #17 after PR #15 is merged | Contributors; corrective action required | Existing PR #17 remains nonconforming until corrected |
| RISK-0009 | Requirements and implementation status diverge → false release confidence | Quality / configuration | Medium | Medium | Maintain traceability and verification log; distinguish main, PR, CI, device and acceptance states; review with every material change | Engineering; mitigation started | Manual evidence maintenance |
| RISK-0010 | Draft or generated changes introduce hidden regression or insecure shortcut → user data or app integrity affected | Quality / security | Medium | High | Review exact diff; tests; static checks; least privilege; no secret exposure; no unverified success claims; pause on material risk | All contributors; ongoing | Review and test coverage are not exhaustive |

## Review rules

- Assign a named human owner and review date before a risk is accepted for a release.
- Reassess likelihood, impact, mitigation effectiveness and residual risk after a relevant incident, architecture change, dependency update or release.
- Critical/high residual risks require an explicit documented decision by the authorized human decision-makers; AI assistants cannot accept risk on the team's behalf.
- Link each risk to affected requirements, PRs, defects and test evidence.
- Use FMEA-lite for high-impact workflows as required by the Master Design & Engineering Standard.
