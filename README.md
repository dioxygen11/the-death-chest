# The Death Chest (Beta)

> **Warning: this mod is in beta.** If there is no air near the place of death, the barrel can replace an existing block, including a chest with items in it. Back up your world before you use it.
>
> **คำเตือน: mod นี้ยังเป็น beta** ถ้ารอบจุดตายไม่มีที่ว่าง ถังอาจวางทับบล็อกเดิม รวมถึงหีบที่มีของ ควร backup โลกก่อนใช้

A server-side Fabric mod that puts your items in a protected barrel when you die, instead of dropping them on the ground.

mod ฝั่ง server ที่เก็บของทั้งหมดไว้ในถังเมื่อตาย แทนการหล่นพื้น และเปิดได้เฉพาะเจ้าของ ([อ่านภาษาไทย](#ภาษาไทย))

## Features

- Your inventory, armor and offhand go into a barrel near where you died
- Left-click or right-click the barrel to get everything back in its original slots
- Only the owner can open it. Other players cannot break it, and explosions do not destroy it
- The owner's name floats above the barrel when a player is within 5 blocks
- The owner sees the barrel glow within 10 blocks
- If you die in the void, the barrel is moved to a valid height
- Barrels are saved with the world and are put back if they go missing
- Does nothing when the `keepInventory` game rule is on

## Versions

| Version | Minecraft | Fabric Loader | Fabric API | Java |
|---|---|---|---|---|
| [3.0.0](https://github.com/dioxygen11/the-death-chest/releases/tag/v3.0.0-mc1.20.1) (latest beta) | 1.20.1 | 0.16.14 or newer | Required | 17 or newer |
| [2.0.0](https://github.com/dioxygen11/the-death-chest/releases/tag/v2.0.0-mc1.20.1) | 1.20.1 | 0.16.14 or newer | Required | 17 or newer |

Pick the file that matches your Minecraft version. See [CHANGELOG.md](CHANGELOG.md) for what changed.

## Install

**Where it goes:** Server. Players do not need to install it. It also works in single-player.

1. Install [Fabric Loader](https://fabricmc.net/use/).
2. Download the `.jar` for your Minecraft version from [Releases](https://github.com/dioxygen11/the-death-chest/releases) and put it in the `mods` folder. Do not use the file ending in `-sources.jar`.
3. Put [Fabric API](https://modrinth.com/mod/fabric-api) for the same Minecraft version in the `mods` folder.

## Known issues

- **If there is no air near the place of death, the barrel can replace an existing block, including a chest with items in it**
- Experience is not stored
- Items with Curse of Vanishing are kept
- Slots added by other mods, such as Trinkets, are not stored
- There is no config file

## Build from source

You need JDK 17.

```bash
./gradlew build
```

The mod is written to `build/libs/`.

Development notes are in [STATUS.md](STATUS.md) (Thai).

## ภาษาไทย

mod ฝั่ง server ที่เก็บของทั้งหมดไว้ในถังเมื่อตาย แทนการหล่นพื้น และเปิดได้เฉพาะเจ้าของ

- ของในกระเป๋า เกราะ และมือซ้ายไปอยู่ในถังใกล้จุดตาย
- คลิกถังเพื่อรับของคืนเข้าช่องเดิม
- เปิดได้เฉพาะเจ้าของ คนอื่นทุบไม่ได้ และระเบิดไม่พัง
- มีชื่อเจ้าของลอยเหนือถัง และเจ้าของเห็นถังเรืองแสงในระยะ 10 บล็อก
- ไม่ทำงานเมื่อเปิด `keepInventory`

**วิธีลง:** ลง Fabric Loader แล้วโหลดไฟล์ `.jar` ที่ตรงกับเวอร์ชัน Minecraft จาก [Releases](https://github.com/dioxygen11/the-death-chest/releases) ไปใส่ในโฟลเดอร์ `mods` พร้อม Fabric API ข้อจำกัดและแผนพัฒนาอยู่ใน [STATUS.md](STATUS.md)

## License

[MIT](LICENSE)
