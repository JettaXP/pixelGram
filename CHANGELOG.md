# Changelog

## 0.56.7 Pixel Circle

- Added Telegram-style `@Replies` chat UI (localized title, no "bot" label, no "Forwarded from" header, reply quote with optional media preview jumping to your original message, "View in chat" jumping to the reply, deleted message/channel pill notices, and Mute/Unmute button instead of text input).
- Added opening chats at the last read message with a wavy "Unread messages" divider, decrementing unread counter in the scroll-to-bottom button, proper forum unread clearing, wavy side lines on all service messages, and clean "left the group" wording.
- Updated Profile screen: circular-to-square Material 3 Expressive action buttons, single-line marquee nickname with edge fade, smooth NFT hover animations, and Android-style Official/Support badge modal dialog (with account creation date perk on own badge and seamless shimmer).
- Updated Settings & Window chrome: themed pixelGram logo icon, `•••` to `pixelGram Preferences` header animation, filled icons for active sections, Android 3-shapes `Other` icon with "Thank You for Your Support!" card & "Supporter Perks" dialog, Slanted letter avatar clip fix, and native Windows 11 Snap Layouts / Snap Assist support.

## 0.56.6 Pixel Circle

- Added crash report dialog ("pixelGram Crashed last time") on launch after an uncaught crash with Close and Copy buttons.
- Added one-time update changelog dialog ("pixelGram updated to <version>") shown once after each app update with a Close button.

## 0.56.5 Pixel Circle

- Increased snowfall speed and added bottom exit margin so snowflakes fall past the bottom edge before disappearing.

## 0.56.4 Pixel Circle

- Moved the icon pack preview row and description directly below the icon pack selector in Appearance settings.

## 0.56.3 Pixel Circle

- Snowfall now starts entering from the top when enabled and lets remaining flakes fall past the bottom when disabled.
- Fixed Settings right-click "Copy link" matching outside actual link bounds.
- Simplified App Icon picker into a single card with top-left icon grid, no duplicate preview, and bottom-right Apply button.

## 0.56.2 Pixel Circle

- Fixed the chat header avatar being clipped by the header pill's rounded corners, so it now renders the avatar shape from your settings cleanly, without unintended rounding or distortion.
- Added a Snow toggle in Appearance: a non-blocking snowfall overlay across the window with slow top-to-bottom snowflakes of random sizes and sinusoidal horizontal drift.
- Fixed App Icon picker layout (no overlapping preview behind cards), kept only the "Google" variant (`pixelGram-Google12.svg`), always show "Apply" button (disabled until changed), and ensured custom app icon overrides the Easter egg icon.

## 0.56.1 Pixel Circle

- Updated Google SVG/PNG app icon variants and fixed App Icon picker alignment, disabled Apply button until changed, and Windows taskbar icon updates.
- Added smooth color/icon transition animations in Settings and polygon morphing for avatar shape previews.
- Fixed Escape key order so chat/username error dialogs close before exiting the chat.
- Restored sender name in the composer Reply bar ("Ответить <имя>") and segment gaps in context menus.
- Credited Slucket for the Google'26 icon in README.

## 0.56.0 Pixel Circle

- Added App Icon subsection in Appearance -> More with dynamic app icon toggle, Google 12 SVG icon option, and Material pill action button.
- Added `pixelGram-Google.svg` and `pixelGram-Google12.svg` icon variants.
- Replaced custom corner slide-out animations with official Google Material 3 Expressive transitions.

## 0.55.8 Slanted

- Audited and fixed Russian and Hebrew translations (including "Mark as read" -> "Прочитать").
- Added Polish, Ukrainian, Belarusian, German, French, and Spanish translations in Language settings.

## 0.55.7 Slanted

- Self-joined members show "joined the group" instead of "Added new members".
- Calls display direction and outcome: missed, declined or canceled, incoming or outgoing, plus duration for answered calls.

## 0.55.6 Slanted

- The photo viewer opens and closes as an in-app overlay on Wayland without white or black flashes.
- The composer caret leads fast typing and settles back, and typing stays smooth at speed.
- New messages enter from their own side and fade in, and forum chats narrow the list instead of collapsing into compact mode.
- Grouped context-menu items have no gaps, the navigation rail moves faster, and the chat list no longer shifts under the overlay menu.
- GRAM wallet transfers render as expressive transfer cards with the amount, comment and peer address.
- The profile manages multiple usernames: pick the main one, activate or deactivate others, and edit the editable username.
- Draft attachments persist across chats and restarts.
- The empty-chat shapes are larger and can slowly rotate, with a new setting.
- Photo zoom starts from the cursor, media opens above profile dialogs, and Escape closes media first.
- The video-note transcribe button and metadata placement are fixed, and the voice recording bar clears the send button.

## 0.55.5 Slanted

- The version and About links sit at the bottom of the side menu.
- Right-clicking a photo in an album replies to that photo instead of the whole album.
- Tapping any folder, including the current one, closes search.
- The username QR window is centered.

## 0.55.4 Slanted

- Scheduled messages open as their own chat-like section with day headers, a clock send button, and voice or video messages that ask for a time first.
- The schedule picker shows the date, the time fields and the dial side by side, and no longer accepts a time in the past.
- Send and record buttons are round, keep their shape when held and fade between colors; the voice button shows a waveform and the lock hint animates in and out.
- The send button menu is segmented and opens above the button.
- Search shows frequent contacts and recent chats, and closes when you switch folders.
- Member tags follow Telegram Desktop: pills for admins and owners, plain gray text for members, and dialogs explaining tags and editing your own.
- Sender names and avatars open the profile of the user, group or channel.
- Profiles show Telegram Premium colors with the emoji pattern, pinned collectibles around the avatar and segmented rows with label pills.
- The side menu groups regular items together and shows the version, build details and an About window at the bottom.
- Inline videos play only while visible and resume where they stopped.
- Album previews in the chat list show several thumbnails, and channel previews show the author's first name for signed posts.
- Very long images are sent as files instead of failing.
- Telegram Stars is translated into Russian.

## 0.55.3 Slanted

- Escape closes the side menu every time, even when nothing inside the window has focus.
- The side menu button no longer gets out of step with the menu after quick clicks.

## 0.55.2 Slanted

- Blurred names in streamer mode fade out softly instead of being cut off at the edges.
- The release name shows the right codename.

## 0.55.1 Slanted

- Settings and profile rows sit in segmented Material 3 Expressive containers again; switches show a check and a cross, like Android 16.
- Streamer mode is translated, can be found in settings search, and its side menu switch moved to Appearance › Side menu and settings.
- Streamer mode turns off again when OBS closes, if it was turned on by OBS.
- Blurred names are no longer cut off at the top.
- Right-clicking a row in your profile opens one menu instead of two, and menus fade out when they close.
- Open My Wallet works from settings, and wallet transactions show the avatars of people you sent to and received from.
- The collectible gift window is smaller and its menu sits above the picture.
- The pixelGram Preferences title no longer jumps when you open it.
- The Windows media flyout shows the album cover, including covers that finish downloading after the track starts.

## 0.55.0 Slanted

- Streamer mode: names, usernames and profile info turn into a blur you can click to peek, phone numbers are covered with Material shapes, avatars become a solid color or initials, and the chat list collapses to avatars. Turn it on from the side menu, at startup, when OBS opens or while OBS records or streams.
- The chat list collapsed to avatars shows folders on the left and has a search button; its width follows the avatar size, which now goes from 32 to 80 dp.
- Chat list previews show Material icons for files, photos, voice messages, pins and other media instead of emoji.
- The mini player progress moves smoothly and its wave flows backwards, like in the full player.
- Notifications on Wayland open in a window the size of the card and are placed by niri, Hyprland and Sway.
- The microphone records through PipeWire or PulseAudio on Linux, with your input devices listed by name.
- Your bio opens for editing only with the pencil, so links and usernames in it can be clicked.
- The album cover no longer shows a placeholder behind it while expanding.
- Sender avatars in messages follow the shape set for that kind of chat.

## 0.54.3 Very Sunny

- Telegram Premium and Stars in settings, Stars payments for bots and paid media, and a native card payment form.
- Premium reply colors with stripes and patterns; emoji statuses sit before badges; text in mini apps can be copied.
- The volume slider follows how loud it sounds instead of changing linearly, so half really is half.
- Clicking a notification brings the window back on Wayland, including niri, Hyprland and Sway.
- The switch between system and pixelGram notifications works on Wayland.
- The side menu no longer covers folders and avatars.
- Photo, video and GIF messages are only as wide as the media.
- Long post signatures no longer squeeze the time into a column.
- Rows in Privacy and Security are visible without hovering.
- The story viewer shows one segment per story posted that day.
- The Support Development dialog opens on top of settings.

## 0.54.2 Very Sunny

- Supporter badges: numbered badges for people who support pixelGram, custom emoji badges for supporters, a Support Development dialog and pg://support links.
- Sticker sets can be searched, with trending sets, and you can create your own sets and add stickers to them.
- Similar channels, stopping polls and dice messages.
- The reply button sits beside stickers.
- Double-clicking message text selects a word; the seen footer animates.
- The chat list moves in step with the side menu while it opens.
- Lyric highlighting spreads across the whole line.
- The player keeps its source while tracks change; the speed buttons are tighter and the volume popup closes on every click.
- The first window fits small screens and opens centered.
- Backups made in pixelGram for Android are recognized and explained instead of failing to import.
- "You" in quotes is translated.

## 0.54.1 Very Sunny

- The player starts the next track even when it isn't downloaded yet: next, taps in the queue and auto-advance no longer get stuck or close the player.
- Scrolling back to the bottom of a chat hides the scroll down button instead of sending you to an older message.
- Folder title is offered only for chips on top; the rail, tabs and capsule always show names with icons.
- Folder chips are a connected button group with larger, clearer unread counters.
- Reactions sit closer to the text.
- Settings links scroll the setting to the middle of the screen with an even highlight.
- The volume slider closes on a second click instead of reopening.
- The attach menu sits the same distance above its button as the new chat menu.
- A new badge.

## 0.54.0 Very Sunny

### Player
- A volume button in the full player opens an Expressive vertical slider.
- Track changes animate in the direction of next or previous, also when shuffling.
- The queue keeps its list after you leave the chat and always shows the current track.
- Speed and view buttons read as one connected group.
- When the mini player is narrow, repeat, speed, profile, full player and close move into a ⋮ menu.
- The video player's play button morphs and its icon animates.

### Chats
- Folders on top can be pills, with a folder title option; top tabs always show names with icons.
- Mentions are underlined and open the profile; the chat opens from its Message button.
- The chat list shows animated typing dots.
- Reactions sit on the same line as the time when they fit, and the bubble grows smoothly when they appear.
- The message menu keeps its width, and only the reaction bar slides wider with the more button when you hover it.
- The message field grows smoothly to new lines.

### Side panel
- Saved Messages shows its overview instead of your own profile.
- Opening the side panel no longer stutters.
- Stories and gifts tabs appear together once both have loaded.

### Settings and fixes
- Interface scale and a few other settings are now saved between launches, and the scale slider moves in clean steps of 5.
- The side menu no longer cuts its content while it opens or closes.
- Telegram icons stay in one style, including the settings gear.
- Clearer Russian text about public wallet balances.
- Message previews and "You" in the chat list are translated.

## 0.53.4 Soft Boom

- In the full player, the cover, title and track number animate when the track changes.
- The full player picks its colors from the cover's most vivid color instead of a muddy average.
- Windows media controls no longer fail when Windows returns no music properties.

## 0.53.3 Soft Boom

- Smooth scrolling follows the wheel or touchpad while you scroll instead of catching up all at once when you stop.

## 0.53.2 Soft Boom

- Apple and Noto 3D emoji download in the background, so the emoji panel shows them right away instead of one by one as you scroll.
- The reaction row in the message menu always has the button that opens every reaction.
- Long messages fold with a fade and a Read more button.
- Links and link previews in your own messages use the bubble's text color, so they no longer blend in.
- Audio, voice and file messages keep the time on the same line instead of an empty strip below.
- The taskbar icon updates when you pin pixelGram while it runs.
- The full player uses iTunes covers for the big cover and its colors.
- The mini player shows the cover, and the time shows elapsed and total; click it to see the time left.

## 0.53.1 Soft Boom

- The side panel narrows the chat like the full player does, instead of growing the window.
- In By window size mode, your messages slide between sides and avatars fade in or out when the chat gets wider or narrower.
- When the chat header is too narrow, call, video call, search and the profile panel button move into the ⋮ menu and come back when there is room.

## 0.53.0 Soft Boom

### Side panel
- Hover the emoji button to peek at emoji, stickers and GIFs; the panel stays while you move onto it and hides when you leave.
- Click the emoji button to dock emoji, stickers and GIFs in a tall panel on the right. The window grows to make room instead of squeezing the chat.
- The new panel button next to ⋮ shows the profile of the current chat or group on the right, and it follows you to other chats.
- The full player opens over the side panel. Pressing the emoji or profile button while it's open shrinks the player to the mini player, and closing the full player brings back what the panel showed before.

### Fixes
- A Restart button on the startup error screen relaunches pixelGram, no trip to the tray needed.
- When the disk is full, pixelGram says so in plain words, clears its own leftover update files and tries again.
- Updates check for free disk space before downloading and never leave a half-downloaded file behind.
- The wave in file and photo transfer rings moves while they load.
- The side menu is no longer cut off at the bottom while it slides out.
- The update panel is translated, including the line with the new version.

## 0.52.5 Puffy Diamond

- The color picker can take a color from a photo: tap the picture button next to the hex field, then click or drag on the photo.
- Send as file in the send button's right-click menu sends photos and videos as documents without compression.
- pixelSettings links work with ?s/key as well as ?s=key, and their previews say Open setting instead of Open channel.
- The blue field in the color picker is labeled B in every language.

## 0.52.4 Puffy Diamond

- Right-click a setting or a settings section to copy its link.
- The pixelGram group gets the official badge.

## 0.52.3 Puffy Diamond

### Money
- Your own profile shows your balance pill too. Tap any balance pill to open the card with the public balance, Open My Wallet and How does it work.
- The card tilts with the mouse and shows stickers of your collectible gifts.
- Send Money on someone's card opens a transfer to their address in your TON wallet app.
- No more NEW badge on the Money button.

### Links and credits
- t.me/pixelSettings links open pixelGram Preferences; add ?s= to highlight a setting.
- tg://credits rolls the credits.

### Stickers and emoji
- The pack menu has Refresh to reload the pack from the server.
- The pack menu has Owner to open the creator's profile, or copy their ID when the profile isn't available.
- Premium emoji no longer nudge the message field while you type.

### Back swipe
- Back swipe fires sooner after you lift your fingers.
- Scrolling sideways over folder tabs, shared media, code blocks and tables no longer starts it.

### Side menu
- No translucent ring around the side menu avatar.
- More room between avatars in the rail, and its scrollbar sits further right.

## 0.52.2 Puffy Diamond

- The wallet card no longer puts the QR button over a long balance: the amount gets smaller and stays next to the button.
- Side menu editor: dragged items move by the distance you drag instead of jumping into the tiles.

## 0.52.1 Puffy Diamond

- The chat list previews rich posts with their first picture and caption instead of "Rich message".
- Video thumbnails in the chat list have a play mark.
- macOS builds are back.

## 0.52.0 Puffy Diamond

### Money
- A Money button in the side menu with a NEW badge, shown when your account has a GRAM wallet.
- The wallet window shows your balance card, Add Funds with your address and QR code, transactions and collectibles. Sending is coming next.
- Profiles show a GRAM balance pill when the person has a wallet.

### Side menu
- Customize the side menu in Appearance: drag items to reorder them, move them between the tiles at the top and the list, use any number of tiles or none, tap to hide and tap again to bring back.
- pixelGram Preferences can be added to the side menu from the hidden items.

### Player
- Next and previous work again, and the queue goes on after a song ends instead of closing the player.
- The playing track highlight in the queue moves smoothly.

### Power saving
- While battery saver is active, the Battery and Animations options turn off and lock; turn off Save Power on Low Battery to change them.

## 0.51.8 Bun

- Save Power on Low Battery: animations and autoplay pause while Windows battery saver, the Linux power-saver profile or macOS Low Power Mode is on, and come back when it turns off. Find it in Power Saving.
- A thin scrollbar in the chat itself.
- Back swipe no longer ends on its own when your fingers pause, doesn't blink, and swipe to reply or scrolling no longer start in the middle of it.
- The warning before opening a file that can run programs is translated.

## 0.51.7 Bun

- Back swipe works like Telegram Desktop: it picks the direction at once, fills in a short distance, pulling back cancels right away, and the arrow follows your fingers without lag. It stays in Experimental settings.

## 0.51.6 Bun

### Look and motion
- Dialogs follow Android 17: a regular title, an outlined Cancel and a filled main button on the right, red buttons for deleting, rounder corners, at most 400 dp wide.
- Animations use the Material 3 Expressive motion springs everywhere, so fades, swaps and size changes feel the same across the app.
- Thin scrollbars in the chat list, the avatar rail, lyrics and the queue. Turn them off in Appearance.
- The send button morphs into a rounded square while pressed.
- The chat list leaves room under the new chat button.

### Chats
- The message menu shows who reacted and who read your message in small groups, with a list on hover, and the read time in private chats.
- The chat list follows your chat to the top after you send a message.
- Click a premium emoji in a text message to see it big with its pack and a View pack button. Emoji-only messages no longer open the pack.
- Pack titles in the emoji and sticker panels open the pack, and holding a GIF previews it big.
- Suggested profile photo messages are shown as a card.
- Usernames in channel and group descriptions are clickable.

### Profiles and contacts
- Tap a name you renamed in a profile to see the original name, tap again to go back.
- Rename and Edit contact show the avatar on top with a camera button on hover, then ask where the photo goes: this device, only for you, or suggested to the person.
- "Photo set by you" shows only in the photo viewer, with the date in your language.
- Opening yourself from a members list or a mention opens your own profile, the members list shows your name, and Saved Messages no longer shows your badges.
- Gift senders open their profile, and community chats you joined are no longer listed as hidden.

### Music
- Songs without a cover get one from the iTunes search, in messages, the player and the system media controls.
- Lyrics karaoke runs smoothly and letters sit on the line.
- Lyrics that were not found while offline are looked up again.
- Share in the player opens the Windows share window with the song file; on Linux and macOS it shows the file in its folder.

### Fixes
- Fixed a crash in the full-screen player.
- Back swipe with the Android arrow is now in Experimental settings and off by default.
- The Telegram icon pack uses outlined icons for contacts, calls, groups and settings.

## 0.51.5 Bun

- Windows: the music shows up in the system media controls (the volume flyout and the quick settings) with the title, the artist and the cover, and its play, pause, next and previous buttons and the media keys control pixelGram.

## 0.51.4 Bun

### Fixes
- Fixed a crash on the newest message while someone is typing.
- Forwarded photos no longer leave empty space when the sender name is long.
- The track title and the heart no longer jump after the cover morph.
- The message field no longer jumps when you insert a premium emoji.
- Hold to seek works while the track is paused.

### Chats
- Spoiler photos are blurred until you click them.
- Comments: the full message menu, replies, forwarding and deleting.
- Send as: pick your account or a channel in groups.
- Premium emoji show in the chat list and the pinned bar, and clicking one opens its pack.
- The slash button in groups moved next to the emoji button and has a frame.
- `>>` and `<<` turn into » and «.
- The forward dialog uses the same folder buttons as the chat list.

### Player
- Lyrics open at the current line right away.
- Enter always sends the message; Space controls the player only right after you used it.

### Profile and contacts
- First and last name fields are stacked, the username field fills the dialog.
- The start page row is gone from your own profile.
- Edit contact shows the avatar on top with a note when you set the photo; local photos show on message avatars too; the photo viewer marks the photo you set.
- Emoji pack windows have the emoji menu: send, copy, copy ID.

### Sign in
- The country code keeps the cursor after +, and jumps to the number once the code is unique.

### Translations
- Gifts, the backup import dialog and the Rounded icons switch are translated.

## 0.51.3 Bun

- Hold a premium emoji in the panel to preview it big, like stickers.
- Right click an emoji: send it, copy it, copy its ID or open its set.
- Music that is still downloading no longer gets stuck at 0:00, and a finished track no longer stays "playing" instead of moving to the next one.
- Repeat all lights up only the arrows, without a filled background.

## 0.51.2 Bun

- Messages made only of premium emoji show them big and without a bubble, like in Telegram: one emoji is the biggest, up to seven get smaller step by step.
- Click a premium emoji to open its pack. The message menu lists the packs used in the message.
- Premium emoji show as themselves in the message field and are a bit bigger in text.
- The typing bubble shows the avatar in one-side mode.
- Music fades out softly on pause and fades back in.
- Sticker panel headers are translated.

## 0.51.1 Bun

- While a back swipe is in progress, the chat no longer scrolls up or down until you let go.
- The back arrow disappears like on Android: a quick pop, then the background and the arrow fade out.
- In Settings the back arrow shows at the window edge instead of the middle of the page.
- Lyrics: each letter fills on its own like in Metrolist, the glow no longer paints the neighbouring letters or gets cut off.
- The player cover no longer flashes a square when its image is not downloaded yet.

## 0.51.0 Bun

- Premium emoji in the emoji panel: recent emoji on top, regular emoji, then your emoji packs with a pack switcher at the bottom.
- Premium emoji work without Premium the same way as in AyuGram and exteraGram: pixelGram, AyuGram and exteraGram users see them, everyone else sees the regular emoji. With Premium, or in Saved Messages, they are sent as real premium emoji.
- Linux: MPRIS media controls. Media keys, the player widget in GNOME and KDE and tools like playerctl can see and control the music.

## 0.50.1 Clamshell

- The back arrow now behaves like the Android edge arrow from LineageOS: a thin bar while you pull, a bouncy circle once it will go back, it stretches if you keep pulling, and shrinks away when it fires or flattens when you let go early.
- The lyrics waiting circle sits in the middle of the line.
- Paid media use the Telegram star icon.
- Remove photo in Edit contact and in Rename, shown only when you set a photo; Rename can set a local photo for groups and channels too.

## 0.50.0 Clamshell

### Music player
- Lyrics: a wavy progress circle waits through intros and long instrumental breaks, and the active line fills letter by letter with a soft edge, a glow and a small nudge (ported from Metrolist). Only about one sung line stays above, the click frames are bigger and the blur is no longer cut.
- The cover grows into the big cover with a spring, without the square flash.
- The three dots menu keeps its width when you open Details.

### Chats
- The touchpad scrolls chats directly, without the lag and the jump on release.
- The back swipe arrow is the LineageOS edge arrow, always in the middle of the window or of the profile, locks the direction like Telegram Desktop and fires reliably on release.
- The typing bubble takes the avatar from the same person's last message.
- Paid media show a blurred preview with an Unlock for stars pill.
- The chat keeps a minimum width next to the player and the side menu, the title shrinks before the badges.
- A smaller gap between the side menu and the chat list.

### Contacts
- Edit contact: original name, a local photo only on this device, a personal photo for contacts that only you see, and suggest photo, from a file or the clipboard. The profile says who set the photo.

### Settings
- Message bubbles, corners, chat folders and the side menu are now inside Appearance; Fonts and Avatars stay as pages, Message actions has its own section and About sits at the bottom of Other.
- Rounded Material icons switch.

## 0.49.3 Soft Burst

- Music player: the lyrics blur is no longer cut at the left edge.
- Music player: track details have their own background instead of showing the lyrics through.

## 0.49.2 Soft Burst

- Hidden phone number: the shapes are full size again, and there are only as many as fit the width of the number.

## 0.49.1 Soft Burst

- The updater no longer offers an older version after updating.
- Grouped message corners follow the rabbitGram Desktop scheme: joined corners on the sender's side are small, the end of a group gets the tail corner.

## 0.49.0 Soft Burst

### Music player
- Tracks start while they are still downloading.
- New wavy seek bar: it stops and flattens on pause, shows the time under the pointer while you drag, and seeking keeps the track paused.
- Three dots menu: forward, share, save to Music, add to or remove from profile, and track details (format, bitrate, sample rate, size, duration, file name and path).
- Shuffle and repeat light up instead of filling; the header shows the chat or profile the music comes from.
- The queue reorders with animations and picks the right track.
- Colors fade smoothly between tracks, the background blobs rest while paused and loop without a jump.
- Lyrics: smoother line changes with a settle at the end of a line, blur above and below, no clipping; sturdier LRCLIB search that skips broken entries.
- The cookie shape settles when paused, the title slides with the cover, music icons no longer disappear.

### Chats
- Messages: by window size, always on one side or always on both sides; one side shows avatars, also in private chats.
- Smooth mouse wheel scrolling.
- Collapsible quotes.
- Jumping to a pinned or quoted message highlights it with a soft tonal band; the down button first returns to where you were.
- The reaction button clears once you have seen the reactions.
- Communities open from the whole avatar, list joined, viewable and hidden chats, and have a card in profiles.
- Forward dialog with folder tabs and rounded chats.
- Wallpapers from Telegram chat themes are shown.
- Steady send and voice button swap.

### Interface
- Back swipe over the chat list goes to the previous folder or opens the side menu; over a chat it leaves the chat.
- Smoother avatars with antialiased edges; phone number shapes are as wide as the number.
- The F11 switch now only allows or blocks full screen.
- Profile photo dates use the 24 hour clock.
- The video player caption is readable and its wave is calmer.
- The pixelGram service bot chat is hidden, muted and archived.
- The setup logo stays still.

## 0.48.0 Clover

### Music player
- A full player opens from the mini player and slides in on the right. The mini player hides while it is open.
- Big cover that shrinks into the thumbnail when you open lyrics or the queue.
- Synced lyrics from LRCLIB: the current line fills letter by letter (or word by word when the lyrics have word timing), upcoming lines are blurred, the edges fade softly, click a line to jump to it and scroll freely. Instrumental tracks and tracks without lyrics get their own screens.
- Queue with covers; drag the handle to reorder.
- Speed 1x / 1.5x / 2x, shuffle, repeat off / all / one, heart to add the track to your profile.
- Hold previous to rewind at 3x and next to fast forward at 4x, with a speed pill and running arrows.
- Wide morphing play button.
- The player takes its colors from the cover, with large blurred blobs slowly drifting behind it.

### Chats
- Rich messages and checklists are shown in chats.
- Failed messages have Retry sending and Cancel sending in the right click menu.
- pixelGram now sends typing, recording voice or video messages and choosing a sticker.
- Messages in a group are joined with small 6dp corners like Telegram for Android; the last one is fully rounded.
- Wide chat: all messages on one side from 700dp, with your own avatar in groups.
- Short messages no longer get extra space from the swipe reply icon.
- The photo viewer pages through all photos of the chat, not just the album.
- Profile photos open full screen with the date they were set.

### Fixes
- Linux: tray icon with a menu on Wayland through AppIndicator.
- Gifts can't be converted to Stars after the sell period ends.
- Release builds retry GitHub API errors.

## 0.47.0 Ghostish

### Chats
- Jumping to a message no longer scrolls when it is already visible, and the message is highlighted with a pulsing ring around the bubble.
- The pinned bar follows the scroll position and shows "Pinned message N / M" without the side bar.
- Calendar from the date pill: jump to a date, or select days and clear history for them.
- In-chat search like Telegram Desktop: calendar button, Saved Messages tags, Unlock without Premium.
- Scheduled messages: right click the send button to send silently, schedule, set a reminder or send when online. Scheduled messages have their own list with edit, copy, send now, reschedule and delete.
- Message groups within 5 minutes, at most 100, with tight spacing inside a group. New messages slide in without a bounce.
- A wide window puts all messages on one side, like Telegram Desktop.
- Select a message with a short vertical drag.
- Reply quotes follow the bubble radius. Replies to deleted messages say "Deleted message".
- Empty private chats show a greeting with a sticker you can send in one click, or the person's own start page.
- Theme links and .tdesktop-theme / .attheme files open a preview, and Apply turns the theme into Material You colors.
- Communities: a badge on community chats and a window with the community's chats.
- Comments button shows recent commenters in the chosen avatar shape.
- Forum topics use their emoji icons. Chat theme changes and new group photos appear as service pills.
- Typing "--" gives an em dash. Spaces only + Enter clears the field and scrolls to the bottom.
- Chat menus like Telegram Desktop: mute durations, mark as unread, add to folder, export history to HTML or JSON, send a gift, disable sharing, local names for groups, channels and bots.

### Media
- Video notes play inline with sound, with a wavy progress ring and a download button.
- Music messages show the album cover, title and performer. Music starts faster.
- Play/pause morphs with a 45° turn, and the player wave flattens on pause.
- GIF panel with natural aspect ratios and a right click menu.
- Files have a wavy download ring with an animated swap.
- Polls: view votes, quick wave when you vote, animated poll settings.
- Zoomed photos follow the cursor while panning.

### Profile and privacy
- Start page in My profile: title, message and sticker people see before they start a chat. Choosing a sticker needs Telegram Premium.
- Privacy dialogs like Telegram Desktop with exception counts, and an exception picker with avatar pills, search and Backspace to remove.
- "Who can find me by my number".
- Birthday shows the localized month and age. Deleted accounts show "Deleted Account" with a ghost avatar.

### Interface
- F11 and a switch in Window settings for full screen.
- Interface scale in Chats settings.
- Touchpad swipe right goes back, with an MD3 indicator.
- Remix Icon pack.
- Chat list: media thumbnails, mention and reaction marks, avatar size, counters in the secondary color, folder name on the active folder only.
- Reactions and symbols like ❤ in the chosen emoji style, with a short pop animation.
- Close animation for menus and an MD3 text context menu.
- Faster tray menu.

### Windows
- Native minimize and restore animation from the taskbar.
- Optional system notifications; clicking one opens the chat.
- Releases ship setup.exe instead of a separate .msi, and updates install through it. Versions up to 0.46.4 need to install 0.47.0 manually once.
- Setup uses the native folder picker, pulses the logo smoothly and shows Update when pixelGram is already installed.

### Linux
- Drag and drop from file managers that send uri-lists.
- Keeps running in the background on Wayland without a tray, with opaque popups.
- matugen hides its setup steps once config.toml has the template.

### Fixes
- Fixed a crash in formatted text selection.
- The crash dialog shows the cause and where to find the log.
- The test notification button no longer scrolls the settings page.

## 0.46.4 Gem

### Mini apps
- Fixed a crash when opening mini apps on Windows: JavaFX is updated to 23.0.2 with a newer WebKit, and mini apps render without the GPU.
- Mini app windows use the pixelGram title bar when the custom title bar is on.
- Bots with a mini app have an Open button next to the message field and in search. Commands appear when you type /. The mini app button is gone from the chat header.

### Chats
- Python results are sent as "Output" with the result in a quote and "Code" with the code in a python code block, labeled in the app language.
- The search loader sits below the found chats.
- QR code edge dots stay inside the backdrop.

### Translations
- The storage section in Advanced is translated, including the size units.

## 0.46.3 Gem

- Calculator in the message field: the answer fades in, blends into the text when inserted, and the Kitty cursor trails to the end of the number.
- Window buttons with the Telegram icon pack use the Telegram Desktop title bar icons, all the same size.
- The Expressive settings style keeps its name in every language.

## 0.46.2 Gem

- Shorter emoji style descriptions.

## 0.46.1 Gem

- The icon pack descriptions and the About text are translated into Russian and Hebrew.
- The emoji style description shows only the selected set.
- Credits moved from About to the README.

## 0.46.0 Gem

### Icon packs
- Choose the icons for the whole app in pixelGram Preferences → Appearance: Material (Google), Solar (480 Design) or Telegram (Telegram Desktop). Each icon is replaced with the closest one from the pack.

### pixelGram Preferences
- The preferences are grouped into General, Appearance, Chats, Window and system, Experimental features and Other, with subsections for fonts, avatars, bubbles, corners, chat folders, the side menu, message actions, the cursor and About.
- The theme and accent colors moved to Chat Settings, with the wallpaper at the top.
- Disable number rounding: show 1,234 views instead of 1.2K.
- Zalgo filter: removes stacked combining symbols from names and messages.
- Chat list title: pixelGram, your username or your own text.
- Folder titles: names with icons, names only or icons only. With icons only, the chat list title shows the open folder's name.
- About has a link to the website and credits for exteraGram, Material Symbols, Solar and Telegram Desktop.

### Chats
- Calculator in the message field: type an example ending with =, like 5+5=, and the answer appears in gray. Press → to insert it.
- Experimental: run Python from messages. With the option on, send .py "code" and pixelGram runs it with the system Python 3, then sends the output and the code in two quotes. Only messages you send are run. PyPI packages can be installed in the same section.

### QR codes
- The QR reveal follows the Android 16 share screen: the code fades in as one layer while the pieces grow outward from the center, dots light up along the backdrop edge first, and the corner rings and their cookie centers come in last.

### Windows installer
- The installer is in English only.

### Translations
- The remaining settings strings are translated into Russian and Hebrew.

## 0.45.1 Sunny

### QR codes
- QR codes now appear with an animation: the background grows in, the code pieces pop out from the center to the edges, then the corner rings and their centers. When the sign-in QR code refreshes, the old code folds away and the new one builds up.
- The centers of the corner marks get a random cookie shape every time a QR code is made.
- In the light theme the QR code background is now visible against the dialog.

### Windows installer
- When installation finishes, the logo turns into a cookie, the checkmark draws in, and the cookie slowly turns.

### Interface
- Removed story posting from the side menu and the channel menu. Stories can still be viewed.
- Removed the version label from the side menu.

### Performance
- Fast scrolling through chats with many GIFs and videos no longer freezes the app. Videos start playing only after they stay on screen for a moment, and at most six play at once.

## 0.45.0 Sunny

### Windows installer
- New pixelGram Setup.exe in Material 3 Expressive: the logo in your theme colors, the install folder with its own folder picker (home, apps, drives, new folder, or the system dialog), a static wavy progress bar that shows the real installation progress and the current step, and a Launch pixelGram checkbox with a Done button at the end. The installer follows the Windows theme and language. The .msi and the portable .zip are still available.

### Accounts
- The Cancel button on the sign-in screen appears only while adding a new account. It no longer shows on the loading screen, where it could remove an account that was already signed in.

## 0.44.1 Puffy

- Fixed a crash when many animated video stickers were shown, for example while scrolling the sticker or emoji panel.
- Fixed a possible crash when starting a call or receiving video in a video chat.
- Fixed a crash when dragging a crop corner at the edge of a photo or cropping a very small photo.
- Search results, mentions and bot results with repeated items no longer crash the list.
- New Rendering setting in Advanced: Auto, DirectX, OpenGL or Software. In Auto mode on Windows, pixelGram switches to OpenGL after it closes unexpectedly twice in a row.

## 0.44.0 Puffy

### Proxy
- New Proxy section in Settings for SOCKS5, HTTP and MTProto proxies, with ping, copy link, edit and delete. The proxy is used by all accounts.
- The sign-in screen has a Proxy button, so you can connect before signing in.
- t.me/proxy and t.me/socks links ask to connect.

### Stories and channels
- Post stories from the side menu: a photo or video, a caption, who can see it, how long it stays and whether it stays on your profile. Channel admins can post stories from the chat menu.
- Manage chat has Reactions (all, some or none), Discussion to link a comments group, Statistics with growth, Boosts with level progress and the boost link, and Join requests.
- Boost channels and groups from the chat menu.

### Chats
- Translate messages into the app language.
- Report messages and chats with Telegram's report reasons.
- Transcribe voice and round video messages.
- Share your location live for 15 minutes, an hour or 8 hours, and stop sharing at any time.
- Admins see pending join requests in the chat, can approve or dismiss them and can require approval for new members.
- The scroll-down button shows whenever you are away from the newest messages, also in channels.
- Scrolling up through long chats is smoother and older messages load earlier.

### Security
- Two-step verification in Privacy and Security: set, change or turn off the cloud password, with a hint and a recovery email.

## 0.43.1 Arrow

- Updating the installed Windows version works again: the installer starts after the app closes, and the app reopens when it finishes. If the install fails, the next start says why.
- The update notice is shown in your language.
- The theme button in the side menu shows Day or Night for the current theme.
- Labels on the side menu buttons stay on one line.
- In the compact chat list next to a forum, the hover and selection highlight follows the avatar shape.

## 0.43.0 Arrow

### Video chats and live streams
- Groups and channels with an active video chat show a bar above the messages with the number of participants and a Join button.
- The video chat window shows participants' video, your camera and screen sharing as tiles, and a participant list with speaking, muted and raised-hand states.
- Controls for microphone, camera, screen sharing, raising your hand and leaving.
- Admins can start a video chat or a live stream from the chat menu, see the RTMP link and stream key, mute participants or let them speak, change their volume, lower hands and end the chat for everyone.
- Live streams in channels can be watched.

### Notifications
- After starting the app, you no longer get notifications for messages that arrived while it was closed.

## 0.42.3 Fan

### Stories and video
- The story viewer opens and closes with a fade and scale animation, and the viewers list slides up from the bottom.
- The viewers list shows likes and other reactions, and the header shows the reaction count.
- Video and story playback no longer slows down: sound is converted to a standard format, and the picture keeps its own steady clock.

### Chats
- Enter confirms the delete message, pin message, delete chat, clear history and block dialogs.
- Jumping to an unread reaction or mention marks it as read, so the badge goes away.
- The mentions folder also shows unread private chats.
- Capitalize sentences also works on pasted text.
- The bot command and mention popups animate out when you erase the / or @.
- Avatars highlight in their own shape on hover instead of a square.
- Holding a chat to preview it takes a little longer, so normal clicks don't open the preview.
- Opening and closing a forum animates smoothly, without text wrapping or jumps.

### Updates and crash reports
- Portable updates show a rounded "pixelGram is updating…" window in your language while the files are replaced.
- Crash reports list the last things the app did before it closed.

## 0.42.2 Fan

- New setting in Chat Settings: Capitalize sentences. When it's on, the first letter of each sentence becomes a capital letter as you type.
- Call buttons shrink and turn when pressed, and the microphone, camera and screen buttons morph from a circle to a cookie shape when switched on.
- The QR code and Cancel buttons on the sign-in screen animate as a Material 3 button group.

## 0.42.1 Fan

### Photo editor
- Text, shapes and stickers open with the first click, even if the mouse moves a little.
- The brush size slider follows the mouse reliably.
- The eraser also removes blur strokes.
- The bottom bar animates like other Material 3 Expressive button groups, and the sticker button has a sticker icon.
- Enter only presses Done in the editor.

### Chats
- Buttons and menu items no longer react to Enter after you click them.
- Menu items highlight edge to edge when pressed.
- Clearing the text of a message you are editing and pressing Enter asks to delete it.
- The attach menu lines up with its button again.

### Crash reports
- If the app closes unexpectedly without an error, the next start saves a crash log with the recent app and TDLib logs.
- Crash dumps from native code in the temp folder are now always collected into the logs folder.

## 0.42.0 Fan

### Photo editor
- Click a photo in the send preview to edit it over a blurred window: rotate, mirror, crop with corner handles and aspect ratios (Original, Square, 3:2, 16:9, 3:4, 9:16, Free).
- Draw with a pen, arrows, a see-through marker that gets stronger where strokes overlap, a blur brush and an eraser, with any color from a full color picker, brush sizes and undo/redo.
- Add stickers, text and shapes (circle, rectangle, star, bubble, arrow, filled or outlined). Move, resize and rotate them. An animated sticker turns the photo into a GIF.
- The send preview has a menu with Send without sound, Schedule message, High Quality and Hide with Spoiler. Without High Quality, photos are sent at the standard 1280 px size like in Telegram.

### Chats
- Swipe a message with the right mouse button or the touchpad to reply, react, pin, forward, copy or select it. Pick the action for each side in Chat Settings.
- Typing can show as a bubble in the chat or only in the header.
- Secret chats: start one from a chat's menu. They show a lock, waiting and cancelled states, and the encryption key.
- Auto-delete timer for chats, and a default timer in Privacy.
- Read all mentions and reactions at once, with jump buttons to unread ones.
- Chat themes and wallpapers. A chat's own wallpaper wins over the global one, and Telegram pattern and gradient backgrounds are drawn.
- Channels with protected content can't be forwarded, copied or saved, and screen capture is blocked while such a chat is open. Pin and Delete only show where they are allowed.
- The chat menu is shorter. Archive and folders live in the chat list menu, and Rename is in the profile menu.

### Groups and channels
- Invite links: primary link, extra links with name, time and user limits or join requests, revoke and delete.

### Gifts
- Collectibles can be worn as your status, transferred, put on sale, shown or hidden on your profile and shared.
- Regular gifts can be upgraded into collectibles.

### Mini apps
- Bot mini apps open in their own window with the Telegram WebApp bridge: theme, main and back buttons, popups, links and sending data.
- Advanced settings: Spoof client as Android makes mini apps see the app as Telegram for Android.

### Settings
- Blocked users list in Privacy.
- The Material You settings style follows regular Material 3 colors.

### Fixes
- Fixed crashes after a few minutes of watching videos, GIFs or live wallpapers, and when scrolling fast through media.
- Notifications show in every corner without freezing, and their sound plays again.
- The attach button is readable in the Vibrant style.
- The tray menu opens without a delay.
- Sticker packs have a right-click menu and can save a sticker as an image.

## 0.41.0 Pentagon

### Gifts
- Gifts play their animation all at once like in Telegram, keep playing while you hover and several can play together.
- Regular gifts open their details, with a menu to show or hide them on your profile or convert them to Stars.
- No white glow when hovering a gift, and the gift grid runs much smoother.

### Topics
- Opening a forum group collapses the chat list to avatars and shows its topics in their own panel next to the chat, with a back button, and topics switch in place instead of opening a mixed feed.

### Groups and channels
- Subscribers, members and admins open their profiles, and a right click offers promote, edit rights, restrict and ban.
- Channel profiles show Mute, Discuss, Manage and More like in Telegram, with Discuss opening the linked discussion group.
- Comments under posts show avatars and open the commenter's profile.

### Stories
- Story sound plays at normal speed.
- Your own stories show who viewed and liked them.
- Reply to a story or like it right from the viewer.

### Chats
- Replies to your messages show your name instead of "You", also in screenshots.
- Files, folders and links open on Windows and macOS even when no app is set for the file type.
- In the Vibrant style, reply names and read checks in your own bubbles stay readable.

### Tray
- The tray menu opens on scaled screens and with the taskbar at the top, and animates in.

### Performance and stability
- Fixed a crash while watching videos, and video frames are no longer copied on every draw.
- Freed native memory from decoded images and stickers, which could make the app run out of memory after long use.
- Images that were already loaded show at once without flicker, Apple and 3D emoji draw cheaper.
- Spoilers and the smooth caret animate at 30 fps and the spoiler shimmer pauses in the background.
- The chat list no longer rebuilds its rows when scrolling starts or stops.
- TDLib loads off the interface thread, so the startup shapes animate smoothly.

### Other
- Logs live in a logs folder: startup.log, crash logs with the date and tdlib.log.
- The sign-in screens and the remaining interface strings are translated.
- The Hide All chats setting is gone.

## 0.40.0 Arch

### Groups and channels
- Manage group or channel: open it from the chat menu or the Manage button in the profile, available to admins.
- Name and description, member permissions by message type (text, photos, videos, stickers and GIFs, music, files, voice and video messages, links, polls and more) and slow mode.
- Administrators: promote members and pick each admin right separately, edit or dismiss existing admins.
- Members, exceptions and removed users: search, restrict, remove from the group, ban with an option to delete all their messages, unban.
- Recent actions: the admin log of the last 48 hours.
- Member tags: set a tag of up to 16 characters in the member card. Tags show next to sender names, purple for the owner, green for admins and neutral for everyone else.

### Topics
- Forum groups show topic tabs above the chat with unread counters.
- A topic opens with its own messages and message field.
- New topics can be created right from the tabs, and topics can be turned on or off in Manage group.

### Chats
- While someone is typing, a small bubble with three bouncing dots appears under the last message and gives way to their message when it arrives.

## 0.39.0 MD

### Look and feel
- Settings style: Expressive segmented cards or a flat Material You list with a highlighted pill, in Appearance.
- Side menu: open it over the chats or let it push them aside, in Appearance.
- Settings open on My Profile, with Add Account and Log out behind the three dots.
- Muted chats get a grey unread badge.

### Chats
- The chat list keeps loading while you scroll instead of stopping at the first 100 chats.
- Drafts come back after you edit or cancel editing a message.
- Edit only shows up where Telegram allows it and tells you when an edit fails; captions of videos, files and audio can be edited too.
- The message field takes the cursor back after you click in the chat or press an inline button.
- Search, mention and inline bot suggestions no longer show results for an older query.

### Media
- Long audio plays as a stream instead of being decoded into memory first.
- Faster playback keeps the voice pitch.
- The gifts grid only builds the gifts you can see, animates them on hover and draws collectible patterns much faster.
- The "Release to cancel" hint no longer covers the recording.

### Speed
- A change to one user, status or file no longer redraws every message and chat row.
- TDLib updates are handled in ordered batches.
- Message text is laid out in one pass, GIFs and videos in chats redraw without rebuilding the message, sticker animations are cached.
- Files are prepared for sending off the interface thread, and call video frames are released right away.

### Fixes
- Images come back after clearing the cache or switching accounts.
- Updates check that the download is complete and no longer hang on a stalled connection.
- Chat windows count as focused: their messages get read and they don't notify.
- Quitting waits for Telegram to close so the last drafts are kept.
- Settings are saved safely, the archive shows its real size, dates and "last seen" are translated, failed lookups retry, removed accounts leave no folders behind and more unsafe file types ask before opening.

## 0.38.1

### Chats
- Double click on your own message can open it for editing: pick Edit under Double click on a message in Chat settings.
- Photos, videos and GIFs keep their own proportions instead of being cropped into a fixed frame, and the bubble fits them.

### Look and feel
- Message and chat menus drop the dark backdrop around their segments, with smaller items and the theme's container colors.
- With only the main folder the folder rail is hidden, the menu button takes its place above the archive.

### Fixes
- Choosing an item in a menu, like Copy text, no longer crashes the app with "RootNodeOwner is already disposed".
- Menus close with their animation instead of leaving a Delete item behind for a moment.
- Double clicking near the edge between two messages no longer starts selecting them.

## 0.38.0 U

### Calls
- Voice and video calls in private chats: call and video call buttons in the chat header, a Material 3 call window with mute, camera, screen sharing by display and end call.
- Incoming calls ring and can be accepted or declined. Four encryption emojis show once the call is connected.
- Calls use NTgCalls. Its library is downloaded from the official release on the first call and checked before use.

### Video messages
- Click the mic to switch to the camera, hold to record a round video. A live preview in the middle of the window and a ring show the 60 second limit; lock and slide to cancel work like voice messages.

### Profiles
- Stories with albums, a story viewer with progress bars and the Story Archive for your own stories.
- Stories and Gifts are tabs next to Photos, Videos and Links, with gift previews on the tab.
- Gifts: collections, unique gifts on their backdrop with the symbol pattern and their number.
- Collectible gifts: t.me/nft links and unique gifts open a card with the owner, the model, backdrop and symbol chances, how many were issued and a copy link button.
- Groups show Members with the member list. Channels you manage show Subscribers and Administrators.
- Right click your own badge to set an emoji or custom emoji and a caption for it.
- Badges next to your name in the side menu.

### Notifications and Sounds
- Rebuilt like the official app: all accounts, taskbar flash, sound volume, name and text in previews, per chat type toggles with exceptions, reactions, events, badge counters and system Focus mode.
- Choose the display, one of six screen positions and how many pop-ups stack.

### Search
- Chat search also finds public users, groups and channels by username.
- A username that doesn't exist shows a "not found" dialog instead of opening the browser, also from bios.

### Speed
- The side menu slides over the chats instead of relaying out the whole window.
- The blinking caret, animated stickers, GIFs and live wallpapers no longer keep the window redrawing all the time; they pause while pixelGram is in the background.
- Wallpapers are scaled once to the chat size.

### Look and feel
- Photo and video viewers open over the app on a translucent backdrop, without a system window frame.
- Videos show download progress and their size in MB or GB; video messages show progress too.
- Tabs are plain pills, Add Account moved to the settings menu and the My Account page is gone.
- Vibrant colors are vivid again.
- Videos show their first frame and length before sending.

### Fixes
- Quotes no longer wrap early and their background covers the whole quote across the bubble.
- No stray corners under the profile banner and under the mini player.
- Enter no longer reopens the attach menu or the new chat menu after clicking them.

## 0.37.0 Burst

### Attach menu
- The paperclip turns into a Material 3 menu: Photo or video, Document, Poll, Checklist, Article, Location and Music.
- Music sends tracks from your profile music.
- Location sends coordinates you paste, including from map links.

### Polls
- New poll editor with a description, photos on the description and options, and up to 12 options.
- Groups: Show Who Voted, Allow Multiple Answers, Allow Adding Options, Allow Revoting, Shuffle Options, Set Correct Answer and Limit Duration.
- Channels: Allow Multiple Answers, Allow Revoting, Shuffle Options, Set Correct Answer, Restrict to Subscribers, Limit by Country and Limit Duration.
- Polls are offered only in groups and channels. Polls show their description, and Retract vote appears only when revoting is allowed.

### Checklists and articles
- Create checklists with up to 30 tasks and choose whether others can add tasks or mark them as done. Sending a checklist needs Telegram Premium.
- New article editor laid out like the official one: a title on top, undo and redo, and a bottom bar with AI, emoji, text styles, lists, tables, formulas and photos.
- Text styles for articles: Heading, Text, Quote, Pullquote, Code and Footer. Ctrl+B, Ctrl+I, Ctrl+U and Ctrl+K work inside the text.
- Every tool is open to everyone. If Telegram refuses an article or an AI request, its answer, like RICH_MESSAGE_UNSUPPORTED, shows up in a pill.
- Checklists and articles from others are shown in chats. You can tick tasks, and long articles open in full.

### Code
- Type three backticks, the language, the code and three backticks again, and it turns into a code block right in the message field, with syntax highlighting.
- Code blocks in messages show the language on top, a copy button and syntax highlighting for Kotlin, Java, Python, JavaScript, TypeScript, C, C++, C#, Go, Rust, Swift, Dart, PHP, Ruby, Bash, SQL, Lua, JSON, YAML, CSS and HTML.
- Code block is also in the formatting menu and on Ctrl+Shift+C.

### Fixes
- Your own posts in channels look like regular posts instead of outgoing bubbles.
- Enter sends a forwarded message instead of opening the forward options.

## 0.36.0 Boom

### Bots
- Bot links no longer start the bot on their own. The chat opens with a big START button at the bottom that shows the start code from the link.
- Bots you have never started show the START button too.

### Safety
- Invite links show the chat first: photo, name, members and description, and you join only with the button.
- Hidden links and bot URL buttons show the real address and ask before opening it.
- Files that can run programs (.exe, .bat, .ps1, .jar, .msi, .lnk, .sh and more) ask before opening.
- Invisible and right-to-left characters are removed from file names, so a file can't pretend to have another extension.
- Only web, TON, mail and phone links go to other apps.
- Settings backups no longer include the passcode, auto-lock, local names or the device name.
- Safer handling of the local link port, download names and update downloads.

### Fixes
- Unknown tg:// links (like proxy links) no longer bounce between the system and pixelGram forever.

## 0.35.4

### Fixes
- Swipe to reply with a touchpad fills about five times faster, the same speed as in Telegram Desktop.

## 0.35.3

### Chats
- Swipe to reply with a touchpad works like Telegram Desktop: the direction locks at the start so scrolling no longer triggers it, the reply happens when you let go past the threshold so you can pull back to cancel, the message stretches a little past it and the reply icon bounces when you reach it.
- Drag files onto a chat in the list to open it with the send preview. Holding files over a chat for a moment opens it too.
- Thanks to Telegram Desktop (GPLv3) for the swipe logic, credited in the README.

## 0.35.2 I-beam

### Cursor
- New Kitty trail cursor style, ported from the kitty terminal's cursor trail. While you type the cursor stays put, on big jumps a trail stretches behind it and pulls in.
- Pick Liquid or Kitty trail in pixelGram Preferences → Cursor. Kitty trail has its own settings for the trail speed and how far the cursor has to jump before the trail starts.
- Thanks to Kovid Goyal and kitty (GPLv3), credited in the README.

