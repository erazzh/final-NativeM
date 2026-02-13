# QA Log

| # | Bug | Steps to Reproduce | Expected | Actual | Fix |
|---|-----|--------------------|----------|--------|-----|
| 1 | 401 error from TMDB | Launch app without token | Movies load | HTTP 401 | Move token to local.properties + interceptor |
| 2 | Empty comment allowed | Send empty comment | Should block | Comment sent | Add validation (non-empty, <=300) |
| 3 | Crash on offline details | Open details offline | Show cache or error UI | Crash | Room cache fallback + UiState.Error |
| 4 | Search spams requests | Type quickly | Debounced requests | Too many calls | debounce(400ms) + cancel previous |
| 5 | Logout keeps user in Home | Press logout | Go to Auth | Stayed in Home | Clear backstack + navigate to Auth |
