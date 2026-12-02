#!/usr/bin/env bash
#
# 发布 KMP + Android 构件到仓库内的 maven-repo/。
# 把 maven-repo/ 推到 gh-pages 后即为公开 Maven 仓库：
#   https://<user>.github.io/KuiklyGuide/maven-repo
#
# iOS / 鸿蒙不通过 Maven 分发，由宿主工程直接集成源码或各自生态分发。

set -euo pipefail
cd "$(dirname "$0")"

./gradlew \
  :KuiklyGuideCore:publishAllPublicationsToLocalRepoRepository \
  :KuiklyGuide:publishAllPublicationsToLocalRepoRepository

echo ""
echo "已发布到 maven-repo/"
echo "下一步（推到 gh-pages）："
echo "  git add maven-repo && git commit -m 'chore(release): publish maven artifacts'"
echo "  git subtree push --prefix maven-repo origin gh-pages"
