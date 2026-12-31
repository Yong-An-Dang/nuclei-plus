# 欢迎使用 `nuclei-plus`

`nuclei ` 用于基于模板跨目标发送请求，从而实现零误报并提供对大量主机的快速扫描。 `nuclei ` 提供对各种协议的扫描，包括 TCP、DNS、HTTP、SSL、File、Whois、Websocket、Headless 等。凭借强大而灵活的模板，`nuclei ` 可用于对各种安全检查进行建模。

`nuclei-plus` 基于 `nuclei ` 之上实现的功能增强的GUI图形界面，并集成了模板管理、项目管理、配置管理和网络空间搜索引擎（Fofa、Hunter）等功能，从而提升 `nuclei ` 的使用体验。

> 开源不易，且行且珍惜！



!!! note

    `nuclei-plus` 基于 nuclei 的概念验证框架GUI



## :material-security: 安全通告

See [the security file](https://github.com/Yong-An-Dang/nuclei-plus/security/policy)!

## :material-checkbox-multiple-marked: 功能特点

- [x] 支持项目管理
- [x] 支持配置管理
- [x] 支持模板管理
- [x] 支持模板编辑
- [x] 支持国际化，默认 `zh_CN`，可在设置中切换 English 或跟随系统
- [x] 适配 ProjectDiscovery nuclei 命令行 v3.11.1
- [x] 支持系统托盘
- [x] 支持多种网络空间引擎接口搜索

## :fontawesome-brands-guilded: 项目构建

- 开发JDK版本要求：JDK 11+

- 编译

  ```bash
  mvn clean package -DskipTests
  ```
  
- 运行

  ```shell
  # jdk11+
  java -jar nuclei-x.x.x.jar
  ```


## :material-download: 下载安装

当前正式版本：`v7.5.21`。

1. 跨平台运行文件： `jar`，[下载最新版本](https://github.com/Yong-An-Dang/nuclei-plus/releases/latest)
1. <del>Windows平台安装包：`exe`</del>
1. 其他平台暂无安装包，请使用 `jar` 包



## :material-file-document-multiple: 使用指南

[nuclei-plus 使用指南](guide/index.md)



## :octicons-package-dependents-16: 依赖库

- JediTerm: [https://github.com/JetBrains/jediterm](https://github.com/JetBrains/jediterm)
- FlatLaf: [https://github.com/JFormDesigner/FlatLaf](https://github.com/JFormDesigner/FlatLaf)
- nuclei: [https://github.com/projectdiscovery/nuclei](https://github.com/projectdiscovery/nuclei)
- RSyntaxTextArea: [https://github.com/bobbylight/RSyntaxTextArea](https://github.com/bobbylight/RSyntaxTextArea)
- More...



## :man_supervillain: 维护者

[@G3G4X5X6](https://github.com/G3G4X5X6)



## :people_holding_hands: 贡献者

See [contributors](https://github.com/Yong-An-Dang/nuclei-plus/graphs/contributors)!

PRs accepted.



## :books: 授权许可

MIT © 2024 勾三股四弦五小六



## :star_struck: 集星趋势 (Stared)

![Stargazers over time](https://starchart.cc/Yong-An-Dang/nuclei-plus.svg)



## :technologist: 技术支持（社区支持）

Having trouble with Pages? Check out our [wiki](https://github.com/Yong-An-Dang/nuclei-plus/wiki) or [Discussions for support](https://github.com/Yong-An-Dang/nuclei-plus/discussions) and we’ll help you sort it out.







