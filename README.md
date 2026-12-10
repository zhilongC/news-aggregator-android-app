# 新闻聚合

用系统 WebView 打开 [https://news.mrcao.tech](https://news.mrcao.tech) 的 Android 壳。桌面名称为「新闻聚合」，包名 `tech.mrcao.news`。站点改版不需要改 App。

当前版本：`versionName` 1.0.3（`versionCode` 4）。

## 行为

- 冷启动先显示炭黑底启动页（龙标与「新闻聚合」）。系统启动窗口也是同一炭黑色，避免白屏。首页内容真正画出来后启动页淡出；主文档加载失败则让出带「重试」的错误页。
- 启动后全屏加载首页。JavaScript 与 DOM storage 已开启，登录态沿用 WebView 默认 Cookie。
- 所有 `http` / `https` 链接（包括外站原文）都留在 WebView 内。
- 仅 `mailto:`、`tel:` 等非 http(s) 链接交给系统（`ACTION_VIEW`）。
- 返回键：WebView 还能后退则后退，否则退出。
- 主文档加载失败时显示简单错误页，点「重试」重新打开首页。
- 没有原生工具栏、下拉刷新或推送。

## 环境

- JDK 17 或更高（本仓库用 Java 17 字节码编译）
- Android SDK：compileSdk / targetSdk 34，build-tools 34.0.0，minSdk 26
- 设置 `ANDROID_HOME`（或由 Android Studio 生成被 git 忽略的 `local.properties`）

## 构建与测试

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

调试 APK：`app/build/outputs/apk/debug/app-debug.apk`

未配置签名时，`assembleRelease` 产出未签名包：`app/build/outputs/apk/release/app-release-unsigned.apk`。

### 侧载签名

1. 生成密钥（不要提交）：

```bash
mkdir -p keystore
keytool -genkeypair -v \
  -keystore keystore/release.keystore \
  -alias news \
  -keyalg RSA -keysize 2048 -validity 10000
```

2. 复制示例并填写密码：

```bash
cp keystore.properties.example keystore.properties
```

`keystore.properties` 与 `*.keystore` 已在 `.gitignore` 中。配置存在时，`assembleRelease` 会签出 `app/build/outputs/apk/release/app-release.apk`。

## 安装

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

或把 APK 拷到手机后允许「未知来源」安装。

## 验收

1. 安装后启动即看到站点首页，可以浏览新闻。
2. 点开原文（其他 http/https 站点）仍留在 App 内，不跳系统浏览器。
3. 系统返回键按站内历史后退；没有历史时再按一次退出。
4. 断网或主文档加载失败时出现错误页，点「重试」可回到 https://news.mrcao.tech。
