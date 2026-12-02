# Contributing

1. 先开 issue 描述场景和期望；涉及公共 API 的改动先对齐设计。
2. 一个 PR 只做一件事，带测试。
3. 提交前运行：

```bash
./gradlew :KuiklyGuideCore:testDebugUnitTest :KuiklyGuide:testDebugUnitTest
./gradlew :KuiklyGuide:compileKotlinJs
```

4. 不要提交 `local.properties`、`build/`、`maven-repo/` 之外的构建产物；生成的 `*.podspec` 已在 `.gitignore`。
5. 代码注释用中文，句末不加句号；公共 API 要有 KDoc，说明生命周期和线程约定。
6. 新增平台能力时，在 README 的「支持情况」里如实标注验证状态，不把「编译通过」写成「已验证」。
