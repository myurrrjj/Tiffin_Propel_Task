# Tiffin

## What I cut and why

- Persistent booking history: bookings are only a demo, so I did not add a separate database for
  them.
- Live delivery-slot refresh: availability is checked again before confirming a booking instead.
- Comprehensive automated tests: I prioritized the core flows and kept the architecture simple.

## Task 1: Analytics

I used a single `Analytics` interface with a Logcat implementation and chose these four events:

- `app_opened`: to understand how often users return to the app.
- `kitchen_opened`: to see which kitchens users are interested in.
- `paywall_shown`: to compare the third-launch offer with intentional subscribe taps.
- `purchase_completed`: to track conversions only after the simulated purchase is saved
  successfully.

## Task 2: Fix what the agent wrote

| Problem                                                   | What goes wrong and how I would fix it                                                                                                                                                      |
|-----------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Hardcoded API key                                         | Anyone can extract the key from the APK and abuse it at our expense. I would keep the secret on a backend, call that backend from the app, and revoke the exposed key.                      |
| Blocking network call on the main thread                  | `readText()` can freeze the UI or throw a `NetworkOnMainThreadException`. Move the network request and parsing to `Dispatchers.IO`.                                                         |
| Non-observable mutable list                               | Compose does not know when `addAll()` changes the list, so the UI may never display the fetched kitchens. Use observable state and assign a new list.                                       |
| List recreated on recomposition and used as an effect key | The loaded data can be lost and the effect can restart unnecessarily. Remember the state and use a stable effect key. Ideally, fetching and state ownership should move into the ViewModel. |

### Corrected code

```kotlin
@Composable
fun KitchenList() {
    var items by remember { mutableStateOf(emptyList<Kitchen>()) }

    LaunchedEffect(Unit) {
        items = withContext(Dispatchers.IO) {
            parse(URL(BASE).readText())
        }
    }

    LazyColumn {
        items(items) { KitchenRow(it) }
    }
}
```

Here, `BASE` points to our own HTTPS backend, which holds the API key. I removed the unused
ViewModel parameter to keep this example focused on the four fixes. In production, I would move the
fetch into the ViewModel and repository, with loading, error and retry states.
`LaunchedEffect(Unit)` runs again when the screen re-enters composition, not on every recomposition.

## Task 3: Release note

**Before publishing:** I would test on my Motorola Edge 50 Pro (Android 16), an API 24 emulator and
Android Studio’s Resizable Emulator to check different screen sizes, orientations and tablet
layouts. I would test search, filters, navigation, the third-launch paywall, the ₹1 trial, the ₹249
renewal date and membership recovery after rotation, process death and force-stop. I would also make
sure paid users never see the purchase offer again.

**What could break:** The app is primarily designed for phones in portrait mode. The kitchen grid is
adaptive, but landscape and larger tablet layouts are not fully optimized. Some screens or dialogs
could become cramped or make poor use of the available space. I would add automated screenshot
checks across form factors and monitor crashes and ANRs by screen size and orientation through
Android vitals and remote error reporting. Logcat alone would not be enough in production.

**Rollback at 11 PM:** Halt the staged rollout, disable new purchases if a remote switch is
available, and ship the last stable code with a higher version code without clearing subscription
data.

**What I would build next, in order:**

1. Real billing and server-verified membership, including renewal, cancellation and purchase
   restoration.
2. A backend for live kitchen availability and persistent bookings.
3. Improve landscape and tablet layouts, and add automated regression and screenshot tests with
   production monitoring.

## Task 4: How I used AI

I mainly used ChatGPT as a coding agent. I estimate that AI wrote approximately 75% of the code.
Since this was a time-limited task, I delegated most of the basic UI implementation and repetitive
code to AI and focused more on getting the core logic, data models, state management and
subscription flow right. I reviewed the generated code and corrected things that did not work or did
not fit the requirements.

**My best prompt (lightly edited for readability):**

> One last thing before we start completing tasks 2, 3 and 4 is to check whether the logic of ₹1
> currently, and then ₹249 being deducted after 24 hours, is already implemented. The UI should
> actually show a simple timer for when ₹249 would be deducted through AutoPay. Let us persist a
> timestamp of sorts that tracks that time difference, and show it properly with minutes also, like 23
> hours, 35 mins, of course neatly in small text only.
>
> I also want the user to be able to click on the member access button to show the subscription
> screen again, with this same timer wired in there and the screen knowing whether the user has
> already subscribed. Remove the whole "You're subscribed" banner in the detail screen since the
> member access tag already shows that. Add the same tag to the home screen, with a logical
> alternative for users who haven't subscribed.
>
> Also, after the 24-hour period is over, the screens should correctly show ₹249 deducted and
> membership active until the date of the next month, so implement that +1 month logic as well. Fetch
> the latest repo to ensure you have the current context, give me the terminal commands, and update
> the agent log.

I chose this prompt because the original implementation persisted whether someone had subscribed but
did not model the actual subscription lifecycle. I wanted the countdown and renewal dates to come
from the same persisted purchase timestamp rather than just be displayed as static UI text.

<details>
<summary>Original prompt, exactly as sent</summary>

> forget testing for the most part, one last thing we need to do before we start completeing task
> 2,3,4 is that tell me whether the logic of rupee 1 currently, and then 249 rupees being already cut
> by the end of 24 hours from now is already implemented, the UI should actualy show a simple hours
> timer, that 249 rupees would be deducted in autopay in 24 hourrs, 23 hours , 22 hours like that,
> like genuinely let us persist a timestamp of sorts that tracks that time difference, maybe let us
> actually show it properly with minutes also like, 23 hours, 35 mins, ofcourse neatly in small only,
> also I also want the user to be able to click on the member access button to again show the
> subscription screen with this same timer wired in there too and that screen also sort of knowing
> whether the user has already subscribed, also let us just remove the whole "Your're subscribed"
> banner that lies in the detail screeen once the membership is redeemed, since the top left corner
> already does show the memberAccess tag neatly, also duplicate the member access tag to the main
> Homescreeen as well, and make it so when not subscribed it shows something else logical small, and
> when subscribed it shows the same member access thing. Also after the 24 hour period is over, I
> assume the screens should correctly show 249 deducated/membeership active until the date of the next
> month so implement that +1 month logic as well. Fetch the latest repo to ensure the current context
> and give the perfect command, think hard, and also update the agentLog.

</details>

**Things AI got wrong and how I caught them:**

- **Shared-element transitions:** The detail screen initially squeezed into the kitchen card and the
  animation sometimes started late. I noticed this while using the app on my phone. I had the agent
  separate the shared container from its content, use a stable kitchen ID and reuse the repository
  cache.
- **Kitchen data model:** The initial model had a single dish string for all meal slots. While
  writing sample kitchen data, I realized it could not represent different dishes for breakfast,
  lunch and dinner across the week. I had it changed to meal sets containing days and a meal-to-dish
  map.
- **Haptic feedback:** Only the filter button was vibrating on my device. I flagged this, and we
  traced it to the haptic feedback types being used. We replaced them with a reusable vibrator
  implementation that supports different feedback intensities.

**Something I fixed myself:** The agent used `kitchenId` inside the hero composable even though it
was out of scope there. I changed the three references back to `kitchen.id`. It was faster to fix
this directly than to send another prompt.

I also used AI to tidy up and organize this README.
