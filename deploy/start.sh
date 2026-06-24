#!/bin/bash
# ============ 一键启动 (Docker Compose) ============
# 先 cd 到项目根目录 (deploy 的上一级)
cd "$(dirname "$0")/.."
echo "项目目录: $(pwd)"
echo "构建并启动大学成绩管理系统..."
if ! docker compose up -d --build; then
  echo "构建失败，请检查错误信息"
  exit 1
fi
echo ""
echo "系统启动成功!"
echo "  前端: http://localhost:5173"
echo "  后端: http://localhost:8080"
echo ""
echo "测试账号:"
echo "  管理员: admin / 123456"
echo "  教  师: t2001001 / 123456"
echo "  学  生: stu_2022010101 / 123456"
echo ""
echo "停止: docker compose down"