# ReceiverCast

Independent Android starter app for testing the receiver's HTTP stream.

## Build
Push this folder to a GitHub repository. Open **Actions** → **Build ReceiverCast APK** → **Run workflow**.
Download the `ReceiverCast-debug` artifact from the completed run.

## Current scope
- Connects to the receiver's known HTTP stream endpoint at port 8085.
- Lets you edit the receiver IP and stream path.
- Tests the HTTP response and plays the stream with AndroidX Media3 ExoPlayer.

This is a first working foundation, not yet automatic channel discovery. The previously captured `/player.13828204` URL may be session-specific and is provided only as a test default.
