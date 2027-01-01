# KernelSU

<img src="https://kernelsu.org/logo.png" width="96" height="96" alt="KernelSU logo">

Personal fork of [KernelSU](https://github.com/tiann/KernelSU) built on `tiann/KernelSU` and [backslashxx](https://github.com/backslashxx)'s `xxKSU` single-unit kernel driver, tracking upstream `main` with downstream kernel updates and automated fork releases.

[![Release](https://img.shields.io/github/v/release/AzyrRuthless/KernelSU?include_prereleases&label=Release&logo=github)](https://github.com/AzyrRuthless/KernelSU/releases)
[![Release CI](https://github.com/AzyrRuthless/KernelSU/actions/workflows/release.yml/badge.svg)](https://github.com/AzyrRuthless/KernelSU/actions/workflows/release.yml)
[![License](https://img.shields.io/github/license/AzyrRuthless/KernelSU?logo=gnu)](LICENSE)

## Differences from upstream

- Tracks `tiann/KernelSU` `main` while replaying the `xxKSU` single-unit kernel implementation (see [kernel/INTERNAL.md](kernel/INTERNAL.md) for driver internals).
- Supports non-GKI and legacy kernels (3.0 through 7.x) alongside GKI LKM builds, with `arm64-v8a` and `armeabi-v7a` (`arm`) kernel hooking (inline ARM64 branch-link hooks, syscall table hooks, LSM hooks, and manual hooks).
- Syncs LKM-safe downstream fixes from [backslashxx/kernel_xiaomi_sm6225](https://github.com/backslashxx/kernel_xiaomi_sm6225) and keeps `selinux_hide` sanitizers, `GFP_NOFS` policy-update protection, `hostsredirect`, and 3x volume-up `fastbootd` rescue enabled.
- Computes `KSU_VERSION` dynamically from git commit history instead of hardcoding a version number.
- Points the Manager app update checker and GitHub link to `AzyrRuthless/KernelSU` releases, including rolling `build-*` prereleases.
- Publishes Manager APKs, `ksud`, `ksuinit`, and `kernelsu.ko` LKM artifacts automatically on push to `main` and on `v*` tags.

## Supported targets

GitHub Actions builds prebuilt `aarch64` LKM (`kernelsu.ko`) artifacts for these GKI KMI targets:

`android12-5.10`, `android13-5.10`, `android13-5.15`, `android14-5.15`, `android14-6.1`, `android15-6.6`, `android16-6.12`, `android17-6.18-kg5`, `android17-6.18-kg6`

CI also builds Android `ksud` binaries for `arm64-v8a`, `armeabi-v7a`, and `x86_64`, plus static Linux musl `ksud` binaries for `aarch64` and `x86_64`.

## Integration

Run from the root of your kernel source tree to integrate the `main` branch:

```sh
curl -LSs "https://raw.githubusercontent.com/AzyrRuthless/KernelSU/main/kernel/setup.sh" | bash -s main
```

To remove the symlink and revert the `Makefile` and `Kconfig` changes:

```sh
curl -LSs "https://raw.githubusercontent.com/AzyrRuthless/KernelSU/main/kernel/setup.sh" | bash -s -- --cleanup
```

You can pass a specific commit SHA or tag instead of `main`. See [kernel/Kconfig](kernel/Kconfig) for driver options (`CONFIG_KSU_HACK_ARM64_BRANCH_LINK`, `CONFIG_KSU_TAMPER_SYSCALL_TABLE`, `CONFIG_KSU_HOSTSREDIRECT`, and related toggles).

## Downloads and documentation

- Fork builds (Manager APK, LKM `kernelsu.ko`, `ksud`, `ksuinit`): [GitHub Releases](https://github.com/AzyrRuthless/KernelSU/releases)
- Upstream KernelSU guide (installation, modules, metamodules, App Profile): [kernelsu.org](https://kernelsu.org/)
- Upstream multilingual READMEs: [docs/README.md](docs/README.md)

## Security

See [SECURITY.md](SECURITY.md) for security reporting guidance.

## License

- Files under `kernel` and `uapi` are licensed under [GPL-2.0-only](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html). The `uapi` headers carry the [Linux-syscall-note](https://spdx.org/licenses/Linux-syscall-note.html).
- All other parts of the repository are licensed under [GPL-3.0-or-later](https://www.gnu.org/licenses/gpl-3.0.html) (see [LICENSE](LICENSE)).

## Credits

- [tiann/KernelSU](https://github.com/tiann/KernelSU): upstream KernelSU project.
- [backslashxx](https://github.com/backslashxx): `xxKSU` kernel driver and downstream kernel work.
- Tashfin Shakeer Rhythm ([Atom-X-Devs/scarlet_xiaomi_sm7325](https://github.com/Atom-X-Devs/scarlet_xiaomi_sm7325)): `selinux_hide` and `GFP_NOFS` kernel fixes.
- [Kernel-Assisted Superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/): original kernel-assisted su concept.
- [Magisk](https://github.com/topjohnwu/Magisk): Android root and module ecosystem.
- [genuine](https://github.com/brevent/genuine/): APK v2 signature validation.
- [Diamorphine](https://github.com/m0nad/Diamorphine): kernel hooking techniques.
