# Supported versions

[Installation](../README.md#installation) · [Fabric](#fabric) · [Quilt](#quilt) · [NeoForge](#neoforge) · [Configuration](configuration.md)

Choose the Beryllium **0.3.0** JAR for your exact Minecraft version and loader.
Java is the minimum game runtime. The other mods are optional. Each version
link opens the matching download, even when its filename names a different
patch release. A dash means there is no recommended file for that row.

- **Client only:** Entity Culling, ImmediatelyFast and Sodium.
- **Single-player or dedicated server:** FerriteCore, Chunky and Lithium.
- In `auto` mode, install any of these independently with their own dependencies.
  [Strict mode](configuration.md#optional-mods) uses [exact profiles](../gradle/compatibility.json).

## Fabric

Install Fabric API if you use Entity Culling or [Chunky](#chunky).
On **1.19**, use ImmediatelyFast **1.1.12**. The newer 1.19.2 file needs
a Minecraft change introduced in 1.19.1. See also [Sodium and Lithium](#sodium-and-lithium)
and [Chunky on Fabric 26.3](#chunky-on-fabric-263).

| Minecraft | Minimum loader | Java | Fabric API | Entity Culling | FerriteCore | ImmediatelyFast | Chunky |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 26.4 | 0.20.1 | 25 | [0.169.4+26.4](https://modrinth.com/mod/fabric-api/version/7GNp109z) | [1.12.3](https://modrinth.com/mod/entityculling/version/kPeEL9g4) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.18.0+26.4](https://modrinth.com/mod/immediatelyfast/version/VMPIPJjH) | [1.5.120](https://modrinth.com/mod/chunky/version/TixXfsPc) |
| 26.3 | 0.20.1 | 25 | [0.169.4+26.3](https://modrinth.com/mod/fabric-api/version/wlxCP3za) | [1.12.3](https://modrinth.com/mod/entityculling/version/GhNW7PQ9) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.17.2+26.3](https://modrinth.com/mod/immediatelyfast/version/T5V2fmpY) | [1.5.116](https://modrinth.com/mod/chunky/version/4TTPJJVn) |
| 26.2 | 0.20.1 | 25 | [0.161.2+26.2](https://modrinth.com/mod/fabric-api/version/DObWGuFb) | [1.12.3](https://modrinth.com/mod/entityculling/version/Ninn8CgH) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.16.6+26.2](https://modrinth.com/mod/immediatelyfast/version/PzdmDwx6) | [1.5.116](https://modrinth.com/mod/chunky/version/4TTPJJVn) |
| 26.1.2 | 0.20.1 | 25 | [0.155.5+26.1.2](https://modrinth.com/mod/fabric-api/version/eWibLX0f) | [1.12.3](https://modrinth.com/mod/entityculling/version/kqX6zOWX) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.15.4+26.1](https://modrinth.com/mod/immediatelyfast/version/5zROBArX) | [1.5.116](https://modrinth.com/mod/chunky/version/4TTPJJVn) |
| 26.1.1 | 0.20.1 | 25 | [0.155.5+26.1.2](https://modrinth.com/mod/fabric-api/version/eWibLX0f) | [1.12.3](https://modrinth.com/mod/entityculling/version/kqX6zOWX) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.15.4+26.1](https://modrinth.com/mod/immediatelyfast/version/5zROBArX) | [1.5.116](https://modrinth.com/mod/chunky/version/4TTPJJVn) |
| 26.1 | 0.20.1 | 25 | [0.155.5+26.1.2](https://modrinth.com/mod/fabric-api/version/eWibLX0f) | [1.12.3](https://modrinth.com/mod/entityculling/version/kqX6zOWX) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.15.4+26.1](https://modrinth.com/mod/immediatelyfast/version/5zROBArX) | [1.5.116](https://modrinth.com/mod/chunky/version/4TTPJJVn) |
| 1.21.11 | 0.20.1 | 21 | [0.141.7+1.21.11](https://modrinth.com/mod/fabric-api/version/aBAd8A8F) | [1.12.3](https://modrinth.com/mod/entityculling/version/TEVSrwME) | [8.2.0](https://modrinth.com/mod/ferrite-core/version/Ii0gP3D8) | [1.14.4+1.21.11](https://modrinth.com/mod/immediatelyfast/version/H6kGSQ5g) | [1.4.55](https://modrinth.com/mod/chunky/version/1CpEkmcD) |
| 1.21.10 | 0.20.1 | 21 | [0.138.4+1.21.10](https://modrinth.com/mod/fabric-api/version/tV4Gc0Zo) | [1.12.3](https://modrinth.com/mod/entityculling/version/wNoOoPMA) | [8.1.0](https://modrinth.com/mod/ferrite-core/version/bPLllEgi) | [1.13.7+1.21.10](https://modrinth.com/mod/immediatelyfast/version/3y7bkspf) | [1.4.52](https://modrinth.com/mod/chunky/version/F3FNq8Q9) |
| 1.21.9 | 0.20.1 | 21 | [0.134.1+1.21.9](https://modrinth.com/mod/fabric-api/version/vczmWJBj) | [1.9.3](https://modrinth.com/mod/entityculling/version/YkqoVa13) | [8.1.0](https://modrinth.com/mod/ferrite-core/version/bPLllEgi) | [1.13.7+1.21.10](https://modrinth.com/mod/immediatelyfast/version/3y7bkspf) | [1.4.52](https://modrinth.com/mod/chunky/version/F3FNq8Q9) |
| 1.21.8 | 0.20.1 | 21 | [0.136.1+1.21.8](https://modrinth.com/mod/fabric-api/version/g58ofrov) | [1.12.3](https://modrinth.com/mod/entityculling/version/W0hm6yXP) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/LdlksamY) | [1.12.6+1.21.8](https://modrinth.com/mod/immediatelyfast/version/zihthChu) | [1.4.40](https://modrinth.com/mod/chunky/version/inWDi2cf) |
| 1.21.7 | 0.20.1 | 21 | [0.129.0+1.21.7](https://modrinth.com/mod/fabric-api/version/JntuF9Ul) | [1.8.2](https://modrinth.com/mod/entityculling/version/5wVZFo2d) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/LdlksamY) | [1.11.2+1.21.7](https://modrinth.com/mod/immediatelyfast/version/WbU84LUp) | [1.4.40](https://modrinth.com/mod/chunky/version/inWDi2cf) |
| 1.21.6 | 0.20.1 | 21 | [0.128.2+1.21.6](https://modrinth.com/mod/fabric-api/version/F5TVHWcE) | [1.8.2](https://modrinth.com/mod/entityculling/version/5wVZFo2d) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/LdlksamY) | [1.10.3+1.21.6](https://modrinth.com/mod/immediatelyfast/version/9JPEk4KN) | [1.4.40](https://modrinth.com/mod/chunky/version/inWDi2cf) |
| 1.21.5 | 0.20.1 | 21 | [0.128.2+1.21.5](https://modrinth.com/mod/fabric-api/version/kKEGlsne) | [1.12.3](https://modrinth.com/mod/entityculling/version/vuqiBheS) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/LdlksamY) | [1.9.7+1.21.5](https://modrinth.com/mod/immediatelyfast/version/AJh4ziDx) | [1.4.36](https://modrinth.com/mod/chunky/version/mhLtMoLk) |
| 1.21.4 | 0.20.1 | 21 | [0.119.4+1.21.4](https://modrinth.com/mod/fabric-api/version/p96k10UR) | [1.12.3](https://modrinth.com/mod/entityculling/version/9ZHqxyOt) | [7.1.3](https://modrinth.com/mod/ferrite-core/version/7KqeXPRS) | [1.8.8+1.21.4](https://modrinth.com/mod/immediatelyfast/version/CbY6NrjY) | [1.4.27](https://modrinth.com/mod/chunky/version/VkAgASL1) |
| 1.21.3 | 0.20.1 | 21 | [0.114.1+1.21.3](https://modrinth.com/mod/fabric-api/version/wLq4rGsB) | [1.12.3](https://modrinth.com/mod/entityculling/version/1ceAm9ns) | [7.1.0-hotfix](https://modrinth.com/mod/ferrite-core/version/a3QXXGz2) | [1.7.2+1.21.3](https://modrinth.com/mod/immediatelyfast/version/2zcdbf00) | [1.4.27](https://modrinth.com/mod/chunky/version/VkAgASL1) |
| 1.21.2 | 0.20.1 | 21 | [0.106.1+1.21.2](https://modrinth.com/mod/fabric-api/version/UEjZZNue) | — | — | [1.7.2+1.21.3](https://modrinth.com/mod/immediatelyfast/version/2zcdbf00) | [1.4.27](https://modrinth.com/mod/chunky/version/VkAgASL1) |
| 1.21.1 | 0.20.1 | 21 | [0.116.19+1.21.1](https://modrinth.com/mod/fabric-api/version/xAFIszFy) | [1.12.3](https://modrinth.com/mod/entityculling/version/THpz6wLh) | [7.0.3](https://modrinth.com/mod/ferrite-core/version/sOzRw3CG) | [1.6.15+1.21.1](https://modrinth.com/mod/immediatelyfast/version/aLnBqxFW) | [1.4.23](https://modrinth.com/mod/chunky/version/RVFHfo1D) |
| 1.21 | 0.20.1 | 21 | [0.102.0+1.21](https://modrinth.com/mod/fabric-api/version/oGwyXeEI) | [1.8.2](https://modrinth.com/mod/entityculling/version/ivkfruZP) | [7.0.0](https://modrinth.com/mod/ferrite-core/version/wmIZ4wP4) | [1.6.15+1.21.1](https://modrinth.com/mod/immediatelyfast/version/aLnBqxFW) | [1.4.23](https://modrinth.com/mod/chunky/version/RVFHfo1D) |
| 1.20.6 | 0.20.1 | 21 | [0.100.8+1.20.6](https://modrinth.com/mod/fabric-api/version/ocg4hG3t) | [1.12.3](https://modrinth.com/mod/entityculling/version/gNrstJY0) | [6.1.1](https://modrinth.com/mod/ferrite-core/version/i9RcCdZv) | [1.3.0+1.20.6](https://modrinth.com/mod/immediatelyfast/version/ISvVqTAo) | [1.4.10](https://modrinth.com/mod/chunky/version/ZrmnYk7q) |
| 1.20.5 | 0.20.1 | 21 | [0.97.8+1.20.5](https://modrinth.com/mod/fabric-api/version/GCdY4I8I) | [1.6.4](https://modrinth.com/mod/entityculling/version/dmSSEQmZ) | [6.1.1](https://modrinth.com/mod/ferrite-core/version/i9RcCdZv) | [1.3.0+1.20.6](https://modrinth.com/mod/immediatelyfast/version/ISvVqTAo) | [1.4.10](https://modrinth.com/mod/chunky/version/ZrmnYk7q) |
| 1.20.4 | 0.20.1 | 17 | [0.97.3+1.20.4](https://modrinth.com/mod/fabric-api/version/BPX6fK06) | [1.12.3](https://modrinth.com/mod/entityculling/version/EVHVAJuF) | [6.0.3](https://modrinth.com/mod/ferrite-core/version/pguEMpy9) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/Idc4tXPI) | [1.3.146](https://modrinth.com/mod/chunky/version/NHWYq9at) |
| 1.20.3 | 0.20.1 | 17 | [0.91.1+1.20.3](https://modrinth.com/mod/fabric-api/version/Yolngp3s) | — | — | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/Idc4tXPI) | [1.3.146](https://modrinth.com/mod/chunky/version/NHWYq9at) |
| 1.20.2 | 0.20.1 | 17 | [0.91.6+1.20.2](https://modrinth.com/mod/fabric-api/version/8GVp7wDk) | [1.12.3](https://modrinth.com/mod/entityculling/version/96jB3pQN) | [6.0.1](https://modrinth.com/mod/ferrite-core/version/unerR5MN) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/Idc4tXPI) | [1.3.146](https://modrinth.com/mod/chunky/version/NHWYq9at) |
| 1.20.1 | 0.20.1 | 17 | [0.92.13+1.20.1](https://modrinth.com/mod/fabric-api/version/yrEIcolH) | [1.12.3](https://modrinth.com/mod/entityculling/version/UwqQdksx) | [6.0.1](https://modrinth.com/mod/ferrite-core/version/unerR5MN) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/Idc4tXPI) | [1.3.146](https://modrinth.com/mod/chunky/version/NHWYq9at) |
| 1.20 | 0.20.1 | 17 | [0.83.0+1.20](https://modrinth.com/mod/fabric-api/version/n2c5lxAo) | [1.6.2-mc1.20.1](https://modrinth.com/mod/entityculling/version/BDwHAdWc) | [6.0.1](https://modrinth.com/mod/ferrite-core/version/unerR5MN) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/Idc4tXPI) | [1.3.146](https://modrinth.com/mod/chunky/version/NHWYq9at) |
| 1.19.4 | 0.20.1 | 17 | [0.87.2+1.19.4](https://modrinth.com/mod/fabric-api/version/nyAmoHlr) | [1.12.3](https://modrinth.com/mod/entityculling/version/5tjWjQiC) | [5.2.0](https://modrinth.com/mod/ferrite-core/version/RbR7EG8T) | [1.2.11+1.19.4](https://modrinth.com/mod/immediatelyfast/version/ezKTj0NE) | [1.3.74](https://modrinth.com/mod/chunky/version/MpJo7JH4) |
| 1.19.3 | 0.20.1 | 17 | [0.76.1+1.19.3](https://modrinth.com/mod/fabric-api/version/jyKnHEDY) | [1.7.3](https://modrinth.com/mod/entityculling/version/IMngHgbZ) | [5.1.0](https://modrinth.com/mod/ferrite-core/version/GHcKib6J) | [1.1.12](https://modrinth.com/mod/immediatelyfast/version/fnLm3B23) | [1.3.53](https://modrinth.com/mod/chunky/version/F7XrnmdD) |
| 1.19.2 | 0.20.1 | 17 | [0.77.0+1.19.2](https://modrinth.com/mod/fabric-api/version/6g95K303) | [1.6.1-mc1.19.2](https://modrinth.com/mod/entityculling/version/twdGLDHv) | [5.0.3](https://modrinth.com/mod/ferrite-core/version/kwjHqfz7) | [1.4.0+1.19.2](https://modrinth.com/mod/immediatelyfast/version/gPV1o5PO) | [1.3.38](https://modrinth.com/mod/chunky/version/wFqA1p32) |
| 1.19.1 | 0.20.1 | 17 | [0.58.5+1.19.1](https://modrinth.com/mod/fabric-api/version/3fY6NddT) | [1.5.2-mc1.19](https://modrinth.com/mod/entityculling/version/R0KPBo5r) | [4.2.1](https://modrinth.com/mod/ferrite-core/version/7epbwkFg) | [1.4.0+1.19.2](https://modrinth.com/mod/immediatelyfast/version/gPV1o5PO) | [1.3.38](https://modrinth.com/mod/chunky/version/wFqA1p32) |
| 1.19 | 0.20.1 | 17 | [0.58.0+1.19](https://modrinth.com/mod/fabric-api/version/3KmOcp6b) | [1.5.2-mc1.19](https://modrinth.com/mod/entityculling/version/R0KPBo5r) | [4.2.1](https://modrinth.com/mod/ferrite-core/version/7epbwkFg) | [1.1.12](https://modrinth.com/mod/immediatelyfast/version/4yVqQKQO) | [1.3.38](https://modrinth.com/mod/chunky/version/wFqA1p32) |
| 1.18.2 | 0.20.1 | 17 | [0.77.0+1.18.2](https://modrinth.com/mod/fabric-api/version/qk28POfr) | [1.6.1-mc1.18.2](https://modrinth.com/mod/entityculling/version/d3CbGntl) | [4.2.1](https://modrinth.com/mod/ferrite-core/version/776Z5oW9) | [1.1.12](https://modrinth.com/mod/immediatelyfast/version/D73h6MNI) | [1.2.164](https://modrinth.com/mod/chunky/version/JJMpSOeW) |
| 1.18.1 | 0.20.1 | 17 | [0.46.6+1.18](https://modrinth.com/mod/fabric-api/version/kbtdliUm) | [1.5.1](https://modrinth.com/mod/entityculling/version/4GD4dwQK) | [4.1.2](https://modrinth.com/mod/ferrite-core/version/FMdIAsIi) | — | [1.2.164](https://modrinth.com/mod/chunky/version/JJMpSOeW) |
| 1.18 | 0.20.1 | 17 | [0.44.0+1.18](https://modrinth.com/mod/fabric-api/version/RSZHmY2f) | [1.5.1](https://modrinth.com/mod/entityculling/version/4GD4dwQK) | [4.0.0](https://modrinth.com/mod/ferrite-core/version/1FrNtQTK) | — | [1.2.164](https://modrinth.com/mod/chunky/version/JJMpSOeW) |
| 1.17.1 | 0.20.1 | 16 | [0.46.1+1.17](https://modrinth.com/mod/fabric-api/version/31ES0yWr) | [1.5.0](https://modrinth.com/mod/entityculling/version/2mzFyULh) | [3.0.3](https://modrinth.com/mod/ferrite-core/version/HjttFjoa) | — | [1.2.147](https://modrinth.com/mod/chunky/version/IoMvLDHx) |
| 1.17 | 0.20.1 | 16 | [0.36.0+1.17](https://modrinth.com/mod/fabric-api/version/nSk00F5M) | [1.5.0](https://modrinth.com/mod/entityculling/version/2mzFyULh) | [3.0.1](https://modrinth.com/mod/ferrite-core/version/hjsymojR) | — | [1.2.147](https://modrinth.com/mod/chunky/version/IoMvLDHx) |
| 1.16.5 | 0.20.1 | 8 | [0.42.0+1.16](https://modrinth.com/mod/fabric-api/version/IQ3UGSc2) | [1.5.2](https://modrinth.com/mod/entityculling/version/Qek7k92S) | [2.1.1](https://modrinth.com/mod/ferrite-core/version/3UkWIj4a) | — | [1.2.54](https://modrinth.com/mod/chunky/version/iwbcBiUq) |
| 1.16.4 | 0.20.1 | 8 | [0.29.3+1.16](https://modrinth.com/mod/fabric-api/version/YC7ealNj) | [1.5.2](https://modrinth.com/mod/entityculling/version/Qek7k92S) | — | — | [1.2.54](https://modrinth.com/mod/chunky/version/iwbcBiUq) |
| 1.16.3 | 0.20.1 | 8 | [0.25.0+build.415-1.16](https://modrinth.com/mod/fabric-api/version/ClXHxfOV) | [1.5.2](https://modrinth.com/mod/entityculling/version/Qek7k92S) | — | — | [1.2.54](https://modrinth.com/mod/chunky/version/iwbcBiUq) |
| 1.16.2 | 0.20.1 | 8 | [0.20.1+build.401-1.16](https://modrinth.com/mod/fabric-api/version/ybc5Fjql) | [1.5.2](https://modrinth.com/mod/entityculling/version/Qek7k92S) | — | — | [1.2.54](https://modrinth.com/mod/chunky/version/iwbcBiUq) |

## Quilt

Use the Quilt JAR of Beryllium. Entity Culling and [Chunky](#chunky) use
Fabric API and the linked Fabric files. On **1.19**, use ImmediatelyFast **1.1.12**.
See [1.17–1.18.1 connections](#quilt-117-to-1181), [26.4 limits](#quilt-264)
and [Sodium and Lithium](#sodium-and-lithium).

| Minecraft | Minimum loader | Java | Fabric API | Entity Culling | FerriteCore | ImmediatelyFast | Chunky |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 26.4 | 0.30.2 | 25 | — | — | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | — | — |
| 26.3 | 0.30.2 | 25 | [0.169.4+26.3](https://modrinth.com/mod/fabric-api/version/wlxCP3za) | [1.12.3](https://modrinth.com/mod/entityculling/version/GhNW7PQ9) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.17.2+26.3](https://modrinth.com/mod/immediatelyfast/version/T5V2fmpY) | [1.5.116](https://modrinth.com/mod/chunky/version/4TTPJJVn) |
| 26.2 | 0.30.2 | 25 | [0.161.2+26.2](https://modrinth.com/mod/fabric-api/version/DObWGuFb) | [1.12.3](https://modrinth.com/mod/entityculling/version/Ninn8CgH) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.16.6+26.2](https://modrinth.com/mod/immediatelyfast/version/PzdmDwx6) | [1.5.116](https://modrinth.com/mod/chunky/version/4TTPJJVn) |
| 26.1.2 | 0.30.2 | 25 | [0.155.5+26.1.2](https://modrinth.com/mod/fabric-api/version/eWibLX0f) | [1.12.3](https://modrinth.com/mod/entityculling/version/kqX6zOWX) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.15.4+26.1](https://modrinth.com/mod/immediatelyfast/version/5zROBArX) | [1.5.116](https://modrinth.com/mod/chunky/version/4TTPJJVn) |
| 26.1.1 | 0.30.2 | 25 | [0.155.5+26.1.2](https://modrinth.com/mod/fabric-api/version/eWibLX0f) | [1.12.3](https://modrinth.com/mod/entityculling/version/kqX6zOWX) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.15.4+26.1](https://modrinth.com/mod/immediatelyfast/version/5zROBArX) | [1.5.116](https://modrinth.com/mod/chunky/version/4TTPJJVn) |
| 26.1 | 0.30.2 | 25 | [0.155.5+26.1.2](https://modrinth.com/mod/fabric-api/version/eWibLX0f) | [1.12.3](https://modrinth.com/mod/entityculling/version/kqX6zOWX) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/d5ddUdiB) | [1.15.4+26.1](https://modrinth.com/mod/immediatelyfast/version/5zROBArX) | [1.5.116](https://modrinth.com/mod/chunky/version/4TTPJJVn) |
| 1.21.11 | 0.30.2 | 21 | [0.141.7+1.21.11](https://modrinth.com/mod/fabric-api/version/aBAd8A8F) | [1.12.3](https://modrinth.com/mod/entityculling/version/TEVSrwME) | [8.2.0](https://modrinth.com/mod/ferrite-core/version/Ii0gP3D8) | [1.14.4+1.21.11](https://modrinth.com/mod/immediatelyfast/version/H6kGSQ5g) | [1.4.55](https://modrinth.com/mod/chunky/version/1CpEkmcD) |
| 1.21.10 | 0.30.2 | 21 | [0.138.4+1.21.10](https://modrinth.com/mod/fabric-api/version/tV4Gc0Zo) | [1.12.3](https://modrinth.com/mod/entityculling/version/wNoOoPMA) | [8.1.0](https://modrinth.com/mod/ferrite-core/version/bPLllEgi) | [1.13.7+1.21.10](https://modrinth.com/mod/immediatelyfast/version/3y7bkspf) | [1.4.52](https://modrinth.com/mod/chunky/version/F3FNq8Q9) |
| 1.21.9 | 0.30.2 | 21 | [0.134.1+1.21.9](https://modrinth.com/mod/fabric-api/version/vczmWJBj) | [1.9.3](https://modrinth.com/mod/entityculling/version/YkqoVa13) | [8.1.0](https://modrinth.com/mod/ferrite-core/version/bPLllEgi) | [1.13.7+1.21.10](https://modrinth.com/mod/immediatelyfast/version/3y7bkspf) | [1.4.52](https://modrinth.com/mod/chunky/version/F3FNq8Q9) |
| 1.21.8 | 0.30.2 | 21 | [0.136.1+1.21.8](https://modrinth.com/mod/fabric-api/version/g58ofrov) | [1.12.3](https://modrinth.com/mod/entityculling/version/W0hm6yXP) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/LdlksamY) | [1.12.6+1.21.8](https://modrinth.com/mod/immediatelyfast/version/zihthChu) | [1.4.40](https://modrinth.com/mod/chunky/version/inWDi2cf) |
| 1.21.7 | 0.30.2 | 21 | [0.129.0+1.21.7](https://modrinth.com/mod/fabric-api/version/JntuF9Ul) | [1.8.2](https://modrinth.com/mod/entityculling/version/5wVZFo2d) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/LdlksamY) | [1.11.2+1.21.7](https://modrinth.com/mod/immediatelyfast/version/WbU84LUp) | [1.4.40](https://modrinth.com/mod/chunky/version/inWDi2cf) |
| 1.21.6 | 0.30.2 | 21 | [0.128.2+1.21.6](https://modrinth.com/mod/fabric-api/version/F5TVHWcE) | [1.8.2](https://modrinth.com/mod/entityculling/version/5wVZFo2d) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/LdlksamY) | [1.10.3+1.21.6](https://modrinth.com/mod/immediatelyfast/version/9JPEk4KN) | [1.4.40](https://modrinth.com/mod/chunky/version/inWDi2cf) |
| 1.21.5 | 0.30.2 | 21 | [0.128.2+1.21.5](https://modrinth.com/mod/fabric-api/version/kKEGlsne) | [1.12.3](https://modrinth.com/mod/entityculling/version/vuqiBheS) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/LdlksamY) | [1.9.7+1.21.5](https://modrinth.com/mod/immediatelyfast/version/AJh4ziDx) | [1.4.36](https://modrinth.com/mod/chunky/version/mhLtMoLk) |
| 1.21.4 | 0.30.2 | 21 | [0.119.4+1.21.4](https://modrinth.com/mod/fabric-api/version/p96k10UR) | [1.12.3](https://modrinth.com/mod/entityculling/version/9ZHqxyOt) | [7.1.3](https://modrinth.com/mod/ferrite-core/version/7KqeXPRS) | [1.8.8+1.21.4](https://modrinth.com/mod/immediatelyfast/version/CbY6NrjY) | [1.4.27](https://modrinth.com/mod/chunky/version/VkAgASL1) |
| 1.21.3 | 0.30.2 | 21 | [0.114.1+1.21.3](https://modrinth.com/mod/fabric-api/version/wLq4rGsB) | [1.12.3](https://modrinth.com/mod/entityculling/version/1ceAm9ns) | [7.1.0-hotfix](https://modrinth.com/mod/ferrite-core/version/a3QXXGz2) | [1.7.2+1.21.3](https://modrinth.com/mod/immediatelyfast/version/2zcdbf00) | [1.4.27](https://modrinth.com/mod/chunky/version/VkAgASL1) |
| 1.21.2 | 0.30.2 | 21 | [0.106.1+1.21.2](https://modrinth.com/mod/fabric-api/version/UEjZZNue) | — | — | [1.7.2+1.21.3](https://modrinth.com/mod/immediatelyfast/version/2zcdbf00) | [1.4.27](https://modrinth.com/mod/chunky/version/VkAgASL1) |
| 1.21.1 | 0.30.2 | 21 | [0.116.19+1.21.1](https://modrinth.com/mod/fabric-api/version/xAFIszFy) | [1.12.3](https://modrinth.com/mod/entityculling/version/THpz6wLh) | [7.0.3](https://modrinth.com/mod/ferrite-core/version/sOzRw3CG) | [1.6.15+1.21.1](https://modrinth.com/mod/immediatelyfast/version/aLnBqxFW) | [1.4.23](https://modrinth.com/mod/chunky/version/RVFHfo1D) |
| 1.21 | 0.30.2 | 21 | [0.102.0+1.21](https://modrinth.com/mod/fabric-api/version/oGwyXeEI) | [1.8.2](https://modrinth.com/mod/entityculling/version/ivkfruZP) | [7.0.0](https://modrinth.com/mod/ferrite-core/version/wmIZ4wP4) | [1.6.15+1.21.1](https://modrinth.com/mod/immediatelyfast/version/aLnBqxFW) | [1.4.23](https://modrinth.com/mod/chunky/version/RVFHfo1D) |
| 1.20.6 | 0.30.2 | 21 | [0.100.8+1.20.6](https://modrinth.com/mod/fabric-api/version/ocg4hG3t) | [1.12.3](https://modrinth.com/mod/entityculling/version/gNrstJY0) | [6.1.1](https://modrinth.com/mod/ferrite-core/version/i9RcCdZv) | [1.3.0+1.20.6](https://modrinth.com/mod/immediatelyfast/version/ISvVqTAo) | [1.4.10](https://modrinth.com/mod/chunky/version/ZrmnYk7q) |
| 1.20.5 | 0.30.2 | 21 | [0.97.8+1.20.5](https://modrinth.com/mod/fabric-api/version/GCdY4I8I) | [1.6.4](https://modrinth.com/mod/entityculling/version/dmSSEQmZ) | [6.1.1](https://modrinth.com/mod/ferrite-core/version/i9RcCdZv) | [1.3.0+1.20.6](https://modrinth.com/mod/immediatelyfast/version/ISvVqTAo) | [1.4.10](https://modrinth.com/mod/chunky/version/ZrmnYk7q) |
| 1.20.4 | 0.30.2 | 17 | [0.97.3+1.20.4](https://modrinth.com/mod/fabric-api/version/BPX6fK06) | [1.12.3](https://modrinth.com/mod/entityculling/version/EVHVAJuF) | [6.0.3](https://modrinth.com/mod/ferrite-core/version/pguEMpy9) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/Idc4tXPI) | [1.3.146](https://modrinth.com/mod/chunky/version/NHWYq9at) |
| 1.20.3 | 0.30.2 | 17 | [0.91.1+1.20.3](https://modrinth.com/mod/fabric-api/version/Yolngp3s) | — | — | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/Idc4tXPI) | [1.3.146](https://modrinth.com/mod/chunky/version/NHWYq9at) |
| 1.20.2 | 0.30.2 | 17 | [0.91.6+1.20.2](https://modrinth.com/mod/fabric-api/version/8GVp7wDk) | [1.12.3](https://modrinth.com/mod/entityculling/version/96jB3pQN) | [6.0.1](https://modrinth.com/mod/ferrite-core/version/unerR5MN) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/Idc4tXPI) | [1.3.146](https://modrinth.com/mod/chunky/version/NHWYq9at) |
| 1.20.1 | 0.30.2 | 17 | [0.92.13+1.20.1](https://modrinth.com/mod/fabric-api/version/yrEIcolH) | [1.6.2-mc1.20](https://modrinth.com/mod/entityculling/version/d20sUcYn) | [6.0.1](https://modrinth.com/mod/ferrite-core/version/unerR5MN) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/Idc4tXPI) | [1.3.146](https://modrinth.com/mod/chunky/version/NHWYq9at) |
| 1.20 | 0.30.2 | 17 | [0.83.0+1.20](https://modrinth.com/mod/fabric-api/version/n2c5lxAo) | [1.6.2-mc1.20](https://modrinth.com/mod/entityculling/version/d20sUcYn) | [6.0.1](https://modrinth.com/mod/ferrite-core/version/unerR5MN) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/Idc4tXPI) | [1.3.146](https://modrinth.com/mod/chunky/version/NHWYq9at) |
| 1.19.4 | 0.30.2 | 17 | [0.87.2+1.19.4](https://modrinth.com/mod/fabric-api/version/nyAmoHlr) | [1.12.3](https://modrinth.com/mod/entityculling/version/5tjWjQiC) | [5.2.0](https://modrinth.com/mod/ferrite-core/version/RbR7EG8T) | [1.2.11+1.19.4](https://modrinth.com/mod/immediatelyfast/version/ezKTj0NE) | [1.3.74](https://modrinth.com/mod/chunky/version/MpJo7JH4) |
| 1.19.3 | 0.30.2 | 17 | [0.76.1+1.19.3](https://modrinth.com/mod/fabric-api/version/jyKnHEDY) | [1.7.3](https://modrinth.com/mod/entityculling/version/IMngHgbZ) | [5.1.0](https://modrinth.com/mod/ferrite-core/version/GHcKib6J) | [1.1.12](https://modrinth.com/mod/immediatelyfast/version/fnLm3B23) | [1.3.53](https://modrinth.com/mod/chunky/version/F7XrnmdD) |
| 1.19.2 | 0.30.2 | 17 | [0.77.0+1.19.2](https://modrinth.com/mod/fabric-api/version/6g95K303) | [1.6.1-mc1.19.2](https://modrinth.com/mod/entityculling/version/twdGLDHv) | [5.0.3](https://modrinth.com/mod/ferrite-core/version/kwjHqfz7) | [1.4.0+1.19.2](https://modrinth.com/mod/immediatelyfast/version/gPV1o5PO) | [1.3.38](https://modrinth.com/mod/chunky/version/wFqA1p32) |
| 1.19.1 | 0.30.2 | 17 | [0.58.5+1.19.1](https://modrinth.com/mod/fabric-api/version/3fY6NddT) | [1.5.2-mc1.19](https://modrinth.com/mod/entityculling/version/R0KPBo5r) | [4.2.1](https://modrinth.com/mod/ferrite-core/version/7epbwkFg) | [1.4.0+1.19.2](https://modrinth.com/mod/immediatelyfast/version/gPV1o5PO) | [1.3.38](https://modrinth.com/mod/chunky/version/wFqA1p32) |
| 1.19 | 0.30.2 | 17 | [0.58.0+1.19](https://modrinth.com/mod/fabric-api/version/3KmOcp6b) | [1.5.2-mc1.19](https://modrinth.com/mod/entityculling/version/R0KPBo5r) | [4.2.1](https://modrinth.com/mod/ferrite-core/version/7epbwkFg) | [1.1.12](https://modrinth.com/mod/immediatelyfast/version/4yVqQKQO) | [1.3.38](https://modrinth.com/mod/chunky/version/wFqA1p32) |
| 1.18.2 | 0.30.2 | 17 | [0.77.0+1.18.2](https://modrinth.com/mod/fabric-api/version/qk28POfr) | [1.6.1-mc1.18.2](https://modrinth.com/mod/entityculling/version/d3CbGntl) | [4.2.1](https://modrinth.com/mod/ferrite-core/version/776Z5oW9) | [1.1.12](https://modrinth.com/mod/immediatelyfast/version/D73h6MNI) | [1.2.164](https://modrinth.com/mod/chunky/version/JJMpSOeW) |
| 1.18.1 | 0.30.2 | 17 | [0.46.6+1.18](https://modrinth.com/mod/fabric-api/version/kbtdliUm) | [1.5.1](https://modrinth.com/mod/entityculling/version/4GD4dwQK) | [4.1.2](https://modrinth.com/mod/ferrite-core/version/FMdIAsIi) | — | [1.2.164](https://modrinth.com/mod/chunky/version/JJMpSOeW) |
| 1.18 | 0.30.2 | 17 | [0.44.0+1.18](https://modrinth.com/mod/fabric-api/version/RSZHmY2f) | [1.5.1](https://modrinth.com/mod/entityculling/version/4GD4dwQK) | [4.0.0](https://modrinth.com/mod/ferrite-core/version/1FrNtQTK) | — | [1.2.164](https://modrinth.com/mod/chunky/version/JJMpSOeW) |
| 1.17.1 | 0.30.2 | 16 | [0.46.1+1.17](https://modrinth.com/mod/fabric-api/version/31ES0yWr) | [1.5.0](https://modrinth.com/mod/entityculling/version/2mzFyULh) | [3.0.3](https://modrinth.com/mod/ferrite-core/version/HjttFjoa) | — | [1.2.147](https://modrinth.com/mod/chunky/version/IoMvLDHx) |
| 1.17 | 0.30.2 | 16 | [0.36.0+1.17](https://modrinth.com/mod/fabric-api/version/nSk00F5M) | [1.5.0](https://modrinth.com/mod/entityculling/version/2mzFyULh) | [3.0.1](https://modrinth.com/mod/ferrite-core/version/hjsymojR) | — | [1.2.147](https://modrinth.com/mod/chunky/version/IoMvLDHx) |
| 1.16.5 | 0.30.2 | 8 | [0.42.0+1.16](https://modrinth.com/mod/fabric-api/version/IQ3UGSc2) | [1.5.2](https://modrinth.com/mod/entityculling/version/Qek7k92S) | [2.1.1](https://modrinth.com/mod/ferrite-core/version/3UkWIj4a) | — | [1.2.54](https://modrinth.com/mod/chunky/version/iwbcBiUq) |
| 1.16.4 | 0.30.2 | 8 | [0.29.3+1.16](https://modrinth.com/mod/fabric-api/version/YC7ealNj) | [1.5.2](https://modrinth.com/mod/entityculling/version/Qek7k92S) | — | — | [1.2.54](https://modrinth.com/mod/chunky/version/iwbcBiUq) |
| 1.16.3 | 0.30.2 | 8 | [0.25.0+build.415-1.16](https://modrinth.com/mod/fabric-api/version/ClXHxfOV) | [1.5.2](https://modrinth.com/mod/entityculling/version/Qek7k92S) | — | — | [1.2.54](https://modrinth.com/mod/chunky/version/iwbcBiUq) |
| 1.16.2 | 0.30.2 | 8 | [0.20.1+build.401-1.16](https://modrinth.com/mod/fabric-api/version/ybc5Fjql) | [1.5.2](https://modrinth.com/mod/entityculling/version/Qek7k92S) | — | — | [1.2.54](https://modrinth.com/mod/chunky/version/iwbcBiUq) |

## NeoForge

Use the linked **Forge** files for **1.20.1**: NeoForge 47.1.106 still uses
Forge entry points. Some releases require a beta loader. See [feature limits](#neoforge-limits),
[Chunky](#chunky) and [Sodium and Lithium](#sodium-and-lithium).

| Minecraft | Minimum loader | Java | Entity Culling | FerriteCore | ImmediatelyFast | Chunky |
| --- | --- | --- | --- | --- | --- | --- |
| 26.4 | 26.4.0.34-beta | 25 | [1.12.3](https://modrinth.com/mod/entityculling/version/fmToN1Hw) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/LtVvw4uS) | [1.18.0+26.4](https://modrinth.com/mod/immediatelyfast/version/owL1mAkO) | [1.5.120](https://modrinth.com/mod/chunky/version/clZl7fXX) |
| 26.3 | 26.3.0.119 | 25 | [1.12.3](https://modrinth.com/mod/entityculling/version/uGQoxx7y) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/LtVvw4uS) | [1.17.2+26.3](https://modrinth.com/mod/immediatelyfast/version/IatdXLZk) | [1.5.116](https://modrinth.com/mod/chunky/version/6GAXXUsj) |
| 26.2 | 26.2.0.95 | 25 | [1.12.3](https://modrinth.com/mod/entityculling/version/2ErFyDzX) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/LtVvw4uS) | [1.16.6+26.2](https://modrinth.com/mod/immediatelyfast/version/kZmU5dU0) | [1.5.116](https://modrinth.com/mod/chunky/version/6GAXXUsj) |
| 26.1.2 | 26.1.2.130 | 25 | [1.12.3](https://modrinth.com/mod/entityculling/version/4VuJpetg) | [9.0.0](https://modrinth.com/mod/ferrite-core/version/LtVvw4uS) | [1.15.4+26.1](https://modrinth.com/mod/immediatelyfast/version/XNvwXxE6) | [1.5.116](https://modrinth.com/mod/chunky/version/6GAXXUsj) |
| 26.1.1 | 26.1.1.15-beta | 25 | — | [9.0.0](https://modrinth.com/mod/ferrite-core/version/LtVvw4uS) | [1.15.4+26.1](https://modrinth.com/mod/immediatelyfast/version/XNvwXxE6) | [1.5.116](https://modrinth.com/mod/chunky/version/6GAXXUsj) |
| 26.1 | 26.1.0.19-beta | 25 | — | [9.0.0](https://modrinth.com/mod/ferrite-core/version/LtVvw4uS) | [1.15.4+26.1](https://modrinth.com/mod/immediatelyfast/version/XNvwXxE6) | [1.5.116](https://modrinth.com/mod/chunky/version/6GAXXUsj) |
| 1.21.11 | 21.11.48 | 21 | [1.12.3](https://modrinth.com/mod/entityculling/version/Vly1AZy4) | [8.2.0](https://modrinth.com/mod/ferrite-core/version/mLI5k2Gi) | [1.14.4+1.21.11](https://modrinth.com/mod/immediatelyfast/version/9Bd41HQq) | [1.4.54](https://modrinth.com/mod/chunky/version/gF4bKpRK) |
| 1.21.10 | 21.10.64 | 21 | [1.12.3](https://modrinth.com/mod/entityculling/version/IHvve3Py) | [8.1.0](https://modrinth.com/mod/ferrite-core/version/G34Jddxu) | [1.13.7+1.21.10](https://modrinth.com/mod/immediatelyfast/version/j6uevn1A) | [1.4.52](https://modrinth.com/mod/chunky/version/mPthj92l) |
| 1.21.9 | 21.9.16-beta | 21 | [1.9.3](https://modrinth.com/mod/entityculling/version/oi6SWG6F) | [8.1.0](https://modrinth.com/mod/ferrite-core/version/G34Jddxu) | [1.13.7+1.21.10](https://modrinth.com/mod/immediatelyfast/version/j6uevn1A) | [1.4.52](https://modrinth.com/mod/chunky/version/mPthj92l) |
| 1.21.8 | 21.8.57 | 21 | [1.12.3](https://modrinth.com/mod/entityculling/version/A5T9tKTR) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/vqv9Um4Q) | [1.12.6+1.21.8](https://modrinth.com/mod/immediatelyfast/version/kefcE2Oq) | [1.4.40](https://modrinth.com/mod/chunky/version/LqL1fnq0) |
| 1.21.7 | 21.7.25-beta | 21 | [1.8.2](https://modrinth.com/mod/entityculling/version/rFvPqrY3) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/vqv9Um4Q) | [1.11.2+1.21.7](https://modrinth.com/mod/immediatelyfast/version/emVJjGLj) | [1.4.40](https://modrinth.com/mod/chunky/version/LqL1fnq0) |
| 1.21.6 | 21.6.20-beta | 21 | [1.8.2](https://modrinth.com/mod/entityculling/version/rFvPqrY3) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/vqv9Um4Q) | [1.10.3+1.21.6](https://modrinth.com/mod/immediatelyfast/version/d8kpGqVx) | [1.4.40](https://modrinth.com/mod/chunky/version/LqL1fnq0) |
| 1.21.5 | 21.5.101 | 21 | [1.12.3](https://modrinth.com/mod/entityculling/version/gg8iE6H8) | [8.0.4](https://modrinth.com/mod/ferrite-core/version/vqv9Um4Q) | [1.9.7+1.21.5](https://modrinth.com/mod/immediatelyfast/version/95M404oY) | [1.4.36](https://modrinth.com/mod/chunky/version/ZvgU4Pog) |
| 1.21.4 | 21.4.161 | 21 | [1.12.3](https://modrinth.com/mod/entityculling/version/s3IKGYrl) | [7.1.3](https://modrinth.com/mod/ferrite-core/version/joOID027) | [1.8.8+1.21.4](https://modrinth.com/mod/immediatelyfast/version/Ld9FGTaa) | [1.4.27](https://modrinth.com/mod/chunky/version/D99gXKQD) |
| 1.21.3 | 21.3.100 | 21 | [1.12.3](https://modrinth.com/mod/entityculling/version/L0LxnJuq) | [7.1.0](https://modrinth.com/mod/ferrite-core/version/HViHO2Oi) | [1.7.2+1.21.3](https://modrinth.com/mod/immediatelyfast/version/Nm2QDRX6) | [1.4.27](https://modrinth.com/mod/chunky/version/D99gXKQD) |
| 1.21.2 | 21.2.1-beta | 21 | — | — | [1.7.2+1.21.3](https://modrinth.com/mod/immediatelyfast/version/Nm2QDRX6) | [1.4.27](https://modrinth.com/mod/chunky/version/D99gXKQD) |
| 1.21.1 | 21.1.268 | 21 | [1.12.3](https://modrinth.com/mod/entityculling/version/pp9lpd91) | [7.0.3](https://modrinth.com/mod/ferrite-core/version/x7kQWVju) | [1.6.15+1.21.1](https://modrinth.com/mod/immediatelyfast/version/EJzmEPZV) | [1.4.23](https://modrinth.com/mod/chunky/version/LuFhm4eU) |
| 1.21 | 21.0.167 | 21 | [1.8.2](https://modrinth.com/mod/entityculling/version/11PvLmko) | [7.0.0](https://modrinth.com/mod/ferrite-core/version/BkJB5PPB) | [1.6.15+1.21.1](https://modrinth.com/mod/immediatelyfast/version/EJzmEPZV) | [1.4.23](https://modrinth.com/mod/chunky/version/LuFhm4eU) |
| 1.20.6 | 20.6.144 | 21 | [1.12.3](https://modrinth.com/mod/entityculling/version/kiNwfRQz) | [6.1.1](https://modrinth.com/mod/ferrite-core/version/HWBrlwWv) | [1.3.0+1.20.6](https://modrinth.com/mod/immediatelyfast/version/J1qWHyyO) | [1.4.10](https://modrinth.com/mod/chunky/version/WrsGq1Qf) |
| 1.20.5 | 20.5.21-beta | 21 | — | [6.1.1](https://modrinth.com/mod/ferrite-core/version/HWBrlwWv) | [1.3.0+1.20.6](https://modrinth.com/mod/immediatelyfast/version/J1qWHyyO) | [1.4.10](https://modrinth.com/mod/chunky/version/WrsGq1Qf) |
| 1.20.4 | 20.4.253 | 17 | [1.12.3](https://modrinth.com/mod/entityculling/version/T6D4FKsm) | [6.0.3](https://modrinth.com/mod/ferrite-core/version/85kC2OMr) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/O4aQrQi5) | [1.3.146](https://modrinth.com/mod/chunky/version/aA6rXoNB) |
| 1.20.3 | 20.3.8-beta | 17 | — | — | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/O4aQrQi5) | [1.3.146](https://modrinth.com/mod/chunky/version/aA6rXoNB) |
| 1.20.2 | 20.2.93 | 17 | [1.12.3](https://modrinth.com/mod/entityculling/version/Z6FOR2Mp) | [6.0.2](https://modrinth.com/mod/ferrite-core/version/tfQSdUpc) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/O4aQrQi5) | [1.3.146](https://modrinth.com/mod/chunky/version/aA6rXoNB) |
| 1.20.1 | 47.1.106 | 17 | [1.12.3](https://modrinth.com/mod/entityculling/version/cpYS7AdN) | [6.0.1](https://modrinth.com/mod/ferrite-core/version/DG5Fn9Sz) | [1.5.6+1.20.4](https://modrinth.com/mod/immediatelyfast/version/6XSg01MA) | [1.3.146 (Forge)](https://modrinth.com/mod/chunky/version/4FTDk9wv) |

## Chunky

Install the linked file on the server or in your single-player instance.
Joining clients do not need Chunky. To resume a task, use `/chunky pause`
before stopping the server, keep the world and Chunky configuration together,
then run `/chunky continue` after restarting.

- **1.16.5 with FerriteCore:** if chunks are missing after reopening the world,
  run Chunky over the same area again.
- **NeoForge 1.21 single-player:** if a `Network Protocol Error` mentions
  `LerpingBossEvent`, reopen the world and rerun the area. `/chunky silent`
  toggles the progress display.

### Chunky on Fabric 26.3

On a dedicated server use the [Fabric table](#fabric) or pair
[Chunky 1.5.66](https://modrinth.com/mod/chunky/version/86FKD9qx) with
[Fabric API 0.165.0+26.3](https://modrinth.com/mod/fabric-api/version/EQKgpeKu).
Keep each Chunky release with its own Fabric API version. The older pair
has a server-only strict profile. Both pairs support
[Lithium 0.26.2](https://modrinth.com/mod/lithium/version/xS0Q8LSi).

## Sodium and Lithium

| Minecraft | Loader | Sodium (client only) | Lithium |
| --- | --- | --- | --- |
| 26.3 | Fabric or Quilt | [0.9.4](https://modrinth.com/mod/sodium/version/WpLMZKBh) | [0.26.6](https://modrinth.com/mod/lithium/version/W9og9eYF) |
| 26.3 | NeoForge | [0.9.4](https://modrinth.com/mod/sodium/version/oDyChBjA) | [0.26.6](https://modrinth.com/mod/lithium/version/30ONJwHt) |
| 26.4 | Fabric | [0.9.4](https://modrinth.com/mod/sodium/version/Q5eO2uNw) | [0.27.0](https://modrinth.com/mod/lithium/version/TeGISspc) |
| 26.4 | NeoForge | [0.9.4](https://modrinth.com/mod/sodium/version/dlZOrj9H) | [0.27.0](https://modrinth.com/mod/lithium/version/s3l6iF12) |

Lithium controls its serializer. Beryllium can pack [mixed local palettes](configuration.md#palette-packing)
inside it on the listed servers. In single-player, this applies to all three
loaders on 26.3 and to NeoForge on 26.4. On Fabric 26.4, Lithium handles all
single-player packing. Sodium is optional and only belongs on clients.

## Quilt 1.17 to 1.18.1

If a connection fails with `MojangBlockListSupplier not a subtype`, add
this to your **client JVM arguments**:

```text
-Dloader.systemLibraries=/absolute/path/to/blocklist-1.0.5.jar
```

Use the full path to Minecraft's `com/mojang/blocklist` library:
`blocklist-1.0.5.jar` for 1.17 and 1.17.1, or `blocklist-1.0.6.jar` for
1.18 and 1.18.1. On 1.17, join from **Multiplayer** after the title
screen loads. Launching with `--server` can open the connection screen
before shaders have loaded on both Fabric and Quilt.

## Quilt 26.4

Quilt Loader 0.30.2 reports Fabric Loader compatibility 0.19.5.
FerriteCore 9.0.0 works on both sides. Chunky 1.5.120, ImmediatelyFast
1.18.0 and the Fabric API needed by Entity Culling 1.12.3 require at least
0.20.0. Lithium 0.27.0 requires 0.20.1.

If your launcher has no Quilt 26.4 profile:

1. Start with Minecraft **26.4** and Java 25. Keep the 26.4 game JAR,
   game libraries and assets.
2. Add the nine loader libraries in `libraries` from Quilt Loader 0.30.2's
   [client profile](https://meta.quiltmc.org/v3/versions/loader/26.3/0.30.2/profile/json)
   or [server profile](https://meta.quiltmc.org/v3/versions/loader/26.3/0.30.2/server/json).
   Use the corresponding `mainClass` (`KnotClient` or `KnotServer`).
3. If your launcher uses `inheritsFrom`, set it to `26.4`. The original
   profiles select `26.3`. Install the **26.4 Quilt** JAR of Beryllium.

## NeoForge limits

- Mixin 0.8.5 on the listed 1.20.2–1.20.6 builds leaves player tracking
  to Minecraft.
- MixinExtras 0.3 or 0.4 on the listed 1.20.2–1.21, 1.21.2, 1.21.6 and
  1.21.7 builds skips `climateLayout`. Climate keys, sorting and bounds
  still work.
- On 1.21.9–1.21.11, Entity Culling's bundled TRansition and TRender
  libraries may log `supported_formats` errors. On 1.21.9, FML 10.0.14 may
  fall back to the default logger if `MLClassLoaderContextSelector` is missing.
