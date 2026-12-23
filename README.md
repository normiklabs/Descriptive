<div style="text-align: center;">

 ![Descriptive](https://cdn.modrinth.com/data/cached_images/6e1bad1d4b5c8179be9fac082f91908792218b05.png)

[![Email](https://img.shields.io/badge/Contact-EA4335?style=for-the-badge&logo=gmail&logoColor=white)](mailto:contact@normik.org)
[![Support on Ko-Fi](https://img.shields.io/badge/Support%20on%20Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/normiklabs)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue?style=for-the-badge)](https://github.com/normiklabs/Descriptive/blob/main/LICENSE)

### Why have a boring white name when you could have _**this**_?

![Descriptive in Action](https://cdn.modrinth.com/data/C9EtSpDt/images/8d53436abc3c540359a6e38549581563c37f3ba9.gif)

*Colors. Formatting. Animations. Your name, your style.*
 
 **⚠️ Project is now in Beta! Expect some bugs. ⚠️**

</div>

---

## 🎨 Pick your color, any color

| Color Mode |  How it looks |
|---|---|
| 🟦 **Solid** | ![Solid Color](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/solid.gif) |
| 🌈 **Rainbow** | ![Rainbow Color](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/rainbow.gif) |
| 🎨 **Gradient** | ![Gradient Color](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/gradient.gif) |

---

## ✍️ Make it ~~highlighted~~

Stack any combination of:

| Style | How it looks |
|---|---|
| **Bold** | ![Bold](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/bold.gif) |
| *Italic* | ![Italic](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/italic.gif) |
| Underline | ![Underline](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/underline.gif) |
| ~~Strikethrough~~ | ![Strikethrough](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/strikethrough.gif) |

Yes, you can select all four at once.

---

## 🎬 Add some movement

| Animation | How it looks |
|---|---|
| 🏀 **Bounce** | ![Bounce Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/bounce.gif) |
| 🌊 **Wave** | ![Wave Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/wave.gif) |
| ⚡ **Glitch** | ![Glitch Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/glitch.gif) |
| 🕰️ **Pendulum** | ![Pendulum Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/pendulum.gif) |
| 💓 **Pulse** | ![Pulse Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/pulse.gif) |
| 😵 **Shake** | ![Shake Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/shake.gif) |
| 🎷 **Swing** | ![Swing Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/swing.gif) |
| 🌀 **Turbulence** | ![Turbulence Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/turbulence.gif) |
| 〰️ **Wiggle** | ![Wiggle Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/wiggle.gif) |
| 🌅 **Fade** | ![Fade Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/fade.gif) |
| 👁️ **Blinking** | ![Blinking Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/blinking.gif) |
| 🪞 **Flipping** | ![Flipping Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/flipping.gif) |
| 📐 **Skewing** | ![Skewing Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/skewing.gif) |
| 🌱 **Growing** | ![Growing Animation](https://raw.githubusercontent.com/normiklabs/Descriptive/main/docs/gifs/growing.gif) |

Pick one animation, stack a few together, or enable them all. It's entirely up to you.

Fine-tune how fast everything plays with the speed slider. Anywhere from a 0.1× speed to an unhinged 5.0× speed.

---

## ✅ Works in Multiplayer

**Here's how it works:**

- **Server has Descriptive installed** — your styled name is shown to everyone automatically, no extra setup needed.
- **Vanilla or unmodded server** — your name styling remains local to your client. Shared styling is transmitted only when the server supports Descriptive, including a Descriptive server on a LAN world.

---

## 🛠️ Development builds

The repository is a single Gradle build with four modules: `common`, `fabric`, `neoforge`, and `paper`. Shared protocol and configuration code lives in `common/src/main/java`; shared Minecraft client rendering code and resources live in `common/src/minecraft/java` and `common/src/minecraft/resources`, and are compiled into both mod-loader builds. Platform modules keep loader entrypoints and networking in their own packages: Fabric groups client and server adapters, NeoForge groups client, network, and server adapters, and Paper groups its plugin entrypoint, config, and network code.

Build every artifact with:

```sh
./gradlew :common:build :fabric:build :neoforge:build :paper:build
```

The project targets Minecraft 26.4 and Java 25.

## 📥 Getting started

### 🎮 Minecraft Client

1. Download **Descriptive** and the [Fabric API](https://modrinth.com/mod/fabric-api).
2. Drop it in your `mods/` folder
3. Boot up Minecraft
4. Launch a world, press `U` or type `/descriptive config` and go customize!

### 🖥️ Minecraft Server
1. Download **Descriptive**
2. Drop it in your server's `mods/` or `plugins/` folder
3. Start the server. You can allow or disallow players to use the mod in the `descriptive-server.toml` file

> ⚠️ Only download from [Modrinth](https://modrinth.com/plugin/descriptive). Don't trust random sites!

---

## 🐛 Something broken?

Open an issue on [GitHub](https://github.com/normiklabs/Descriptive/issues). Describe your issue, include what version you're on, what other mods you have and any crash logs. We'll sort it out.

---

## 📩 Contact

Reach out to us at contact@normik.org

---

<div style="text-align: center;">

*Enjoyed it? A ⭐ on GitHub or a ❤️ on Modrinth genuinely makes our day.*

</div>
