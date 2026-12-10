# Protocol and implementation notes

The app keeps a complete desired AC state and encodes it on every button press. It sends eight bytes using Gree's 64-bit protocol at 38 kHz, least-significant bit first within each byte. The pulse sequence has a 9000/4500 μs header, 620 μs bit marks, 1600/540 μs spaces for one/zero, a three-bit `010` marker and a 19980 μs gap between four-byte blocks. A trailing 620 μs mark and 19980 μs space finish the message.

The last byte's high nibble is a checksum: start at 10; add the low nibbles of bytes 0–3 and high nibbles of bytes 4–6; keep the low four bits. The byte layout and model A power bit are based on the [IRremoteESP8266 Gree header](https://github.com/crankyoldgit/IRremoteESP8266/blob/master/src/ir_Gree.h) and [sender implementation](https://github.com/crankyoldgit/IRremoteESP8266/blob/master/src/ir_Gree.cpp). The checksum matches its [Kelvinator checksum implementation](https://github.com/crankyoldgit/IRremoteESP8266/blob/master/src/ir_Kelvinator.cpp). This is an independently written small Java implementation for Android, not a copy of that C++ library.

`ConsumerIrManager` requires an Android device with a built-in IR emitter. The app checks for 38 kHz support before transmission. [Android's API reference](https://developer.android.com/reference/android/hardware/ConsumerIrManager) documents the transmitter and microsecond pattern format.

The app supports the YAW1F and YBOFB variations and core settings only. It cannot detect whether the AC received a command. Test physical compatibility with the exact indoor unit and remote model before describing a release as tested hardware support.
