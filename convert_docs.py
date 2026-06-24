# -*- coding: utf-8 -*-
"""Generate both Word documents for the teaching scheduling system."""
import os, re
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.oxml.shared import OxmlElement

BASE = r"C:\Users\Administrator\Desktop\教学排课管理系统"

def set_font(run, size=11, bold=False, color=None):
    run.font.name = "Times New Roman"
    run.font.size = Pt(size)
    run.bold = bold
    if color:
        run.font.color.rgb = color
    rPr = run.element.get_or_add_rPr()
    rFonts = rPr.find(qn("w:rFonts"))
    if rFonts is None:
        rFonts = OxmlElement("w:rFonts")
        rPr.insert(0, rFonts)
    rFonts.set(qn("w:eastAsia"), "宋体")
    rFonts.set(qn("w:ascii"), "Times New Roman")
    rFonts.set(qn("w:hAnsi"), "Times New Roman")

def add_heading_styled(doc, text, level=2):
    h = doc.add_heading(text, level=level)
    sizes = {1: 16, 2: 14, 3: 12, 4: 11}
    for r in h.runs:
        set_font(r, size=sizes.get(level, 12), bold=True)
    return h

def add_para(doc, text, size=11, bold=False, color=None, indent=None):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(2)
    p.paragraph_format.space_after = Pt(2)
    p.paragraph_format.line_spacing = 1.5
    if indent:
        p.paragraph_format.left_indent = Cm(indent)
    run = p.add_run(text)
    set_font(run, size=size, bold=bold, color=color)
    return p

def add_note(doc, text):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(4)
    p.paragraph_format.space_after = Pt(4)
    p.paragraph_format.left_indent = Cm(0.5)
    run = p.add_run(text)
    set_font(run, size=10, color=RGBColor(0x99, 0x66, 0x00))
    run.italic = True

def add_code(doc, text):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(4)
    p.paragraph_format.space_after = Pt(4)
    p.paragraph_format.left_indent = Cm(1)
    p.paragraph_format.line_spacing = 1.0
    run = p.add_run(text)
    run.font.name = "Consolas"
    run.font.size = Pt(9)
    run.font.color.rgb = RGBColor(0x33, 0x33, 0x33)
    rPr = run.element.get_or_add_rPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), "F5F5F5")
    rPr.append(shd)

def add_table(doc, headers, data):
    tbl = doc.add_table(rows=len(data)+1, cols=len(headers))
    tbl.style = "Light Grid Accent 1"
    for ci, h in enumerate(headers):
        cell = tbl.rows[0].cells[ci]
        cell.text = ""
        p = cell.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        set_font(p.add_run(h), size=10, bold=True)
    for ri, row in enumerate(data):
        for ci, val in enumerate(row):
            cell = tbl.rows[ri+1].cells[ci]
            cell.text = ""
            p = cell.paragraphs[0]
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            set_font(p.add_run(str(val)), size=10)
    doc.add_paragraph()

def faq(doc, q, a):
    p = doc.add_paragraph()
    set_font(p.add_run("问：" + q), bold=True)
    add_para(doc, "答：" + a)

def setup_doc():
    doc = Document()
    for section in doc.sections:
        section.top_margin = Cm(2.5)
        section.bottom_margin = Cm(2.5)
        section.left_margin = Cm(2.5)
        section.right_margin = Cm(2.5)
    style = doc.styles["Normal"]
    style.font.size = Pt(11)
    style.paragraph_format.line_spacing = 1.5
    return doc

def add_title(doc, text):
    t = doc.add_heading(text, level=0)
    t.alignment = WD_ALIGN_PARAGRAPH.CENTER
    for r in t.runs:
        set_font(r, size=22, bold=True, color=RGBColor(0x1A, 0x5C, 0x8A))


# ===== INSTALLATION DOC =====
def build_install():
    doc = setup_doc()
    add_title(doc, "教学排课管理系统 — 软件安装说明")

    add_heading_styled(doc, "一、环境要求", 2)
    add_para(doc, "运行本系统前，请确保电脑已安装以下软件：")
    add_table(doc, ["软件", "版本要求", "用途"], [
        ["JDK", "17 或更高", "运行后端程序"],
        ["MySQL", "8.0 或更高", "数据存储"],
        ["Node.js", "16.x 或更高", "运行前端页面"],
        ["Maven", "3.6+（可选）", "编译后端代码"],
    ])

    add_heading_styled(doc, "二、安装步骤", 2)

    add_heading_styled(doc, "第一步：安装 MySQL", 3)
    add_para(doc, "下载安装 MySQL 8.0+，安装时记下 root 密码。安装后创建数据库：")
    add_code(doc, "CREATE DATABASE IF NOT EXISTS `教学管理系统`\n  DEFAULT CHARACTER SET utf8mb4\n  COLLATE utf8mb4_unicode_ci;")
    add_note(doc, "提示：数据库表结构会在后端首次启动时自动创建，无需手动运行 SQL 文件。")

    add_heading_styled(doc, "第二步：配置并启动后端", 3)
    add_para(doc, "1. 打开 application.yml（路径：system/springboot/src/main/resources/），将 username 和 password 改为你的 MySQL 账号密码。")
    add_code(doc, "spring:\n  datasource:\n    username: root       # 改为你的 MySQL 用户名\n    password: 123456     # 改为你的 MySQL 密码")
    add_para(doc, "2. 编译并启动：")
    add_code(doc, "cd system/springboot\nmvn clean package -DskipTests\ncd target\njava -jar springboot-0.0.1-SNAPSHOT.jar")
    add_note(doc, "启动成功后日志会显示管理员账号密码。也可在 IDE 中直接运行 SpringbootApplication.java。")

    add_heading_styled(doc, "第三步：启动前端", 3)
    add_para(doc, "打开另一个命令行窗口：")
    add_code(doc, "cd system/vue\nnpm install --registry=https://registry.npmmirror.com\nnpm run dev")
    add_para(doc, "在浏览器中打开 http://localhost:5173 即可访问系统登录页面。")

    add_heading_styled(doc, "三、默认账号", 2)
    add_table(doc, ["角色", "账号", "密码"], [["管理员", "admin", "admin"]])
    add_note(doc, "教师和学生账号需由管理员在系统中创建（用户管理 → 新增）。")

    add_heading_styled(doc, "四、注意事项", 2)
    for n in [
        "启动顺序：必须先启动后端（Spring Boot），再启动前端（Vite）。",
        "端口冲突：后端默认 9090，前端默认 5173。修改后端端口后需同步修改前端 .env 文件中的 VITE_BASE_URL。",
        "数据库编码：数据库必须使用 utf8mb4 编码，否则中文可能显示为乱码。",
        "自动建表：后端首次启动会自动创建所有表并插入示例数据。如需重置，删库重建即可。",
        "国内用户：npm install 失败时设置镜像源：npm config set registry https://registry.npmmirror.com",
    ]:
        add_para(doc, "• " + n)

    add_heading_styled(doc, "五、常见问题", 2)
    faq(doc, "数据库连接失败", "检查 MySQL 服务是否启动，application.yml 中的账号密码是否正确，数据库是否已创建。")
    faq(doc, "Maven 编译失败", "确认 JDK 版本为 17+（java -version），尝试 mvn clean package -DskipTests 重新编译。")
    faq(doc, "前端页面空白", "确认后端已启动，检查 .env 中的后端地址是否正确，按 F12 查看控制台报错。")
    faq(doc, "npm install 报错", "删除 node_modules 目录，设置国内镜像源，重新 npm install。")

    doc.save(os.path.join(BASE, "软件安装说明书.docx"))
    print("软件安装说明书.docx OK")


# ===== USER MANUAL DOC =====
def build_manual():
    doc = setup_doc()
    add_title(doc, "教学排课管理系统 — 使用说明书")

    add_heading_styled(doc, "一、系统简介", 2)
    add_para(doc, "教学排课管理系统是面向学校的课程编排与管理平台，提供智能自动排课、课表查询、教材管理、教室申请等功能。系统支持三种角色：")
    add_table(doc, ["角色", "定位", "核心职责"], [
        ["管理员 (ADMIN)", "系统管理者", "基础数据维护、智能排课、审批管理"],
        ["教师 (TEACHER)", "授课教师", "查看课表、管理学生"],
        ["学生 (STUDENT)", "学习者", "查看课表、申请教室"],
    ])
    add_para(doc, "系统地址：http://localhost:5173（默认）。页面结构为顶部导航栏 + 左侧菜单 + 右侧内容区。")

    add_heading_styled(doc, "二、登录与注册", 2)
    add_para(doc, "在登录页输入账号、密码，选择角色后登录。默认管理员账号 admin，密码 admin。可点击注册链接注册新账号。左侧菜单底部可退出系统。")

    add_heading_styled(doc, "三、通用操作", 2)
    for s in ["搜索筛选：页面顶部输入条件后点击查询。", "分页导航：表格底部切换每页显示条数。", "新增/编辑/删除：点击对应按钮操作。", "个人信息：所有角色均可修改个人资料和密码。"]:
        add_para(doc, "• " + s)

    add_heading_styled(doc, "四、管理员操作指南", 2)

    add_heading_styled(doc, "4.1 系统首页", 3)
    add_para(doc, "显示系统统计数据概览（班级数、教师数、学生数）。")

    add_heading_styled(doc, "4.2 用户管理", 3)
    add_para(doc, "用户信息：管理所有账号（增删改查）。学生管理：维护学生详细信息。")

    add_heading_styled(doc, "4.3 基础数据（排课前准备）", 3)
    add_para(doc, "按顺序维护以下数据：教师管理（学科、职称）→ 班级管理（班级名称、年级）→ 教室管理（名称、容量、位置）→ 教材管理（关键！必须关联授课教师，排课时自动推荐教师）。")

    add_heading_styled(doc, "4.4 排课管理（核心功能）", 3)
    add_para(doc, "智能排课（三步向导）：① 选择班级 → 添加课程（选教材、设课时、定教师）② 选择可用教室 ③ 执行排课。算法基于 DFS 回溯 + Drools 规则引擎，支持单/双/每周三种模式。课表查询：二维表格展示，支持导出 Excel。班级分班：分配学生到班级。教室申请审批：审批学生申请。")

    add_heading_styled(doc, "五、教师操作指南", 2)
    add_para(doc, "查看个人课表（二维表格）、排课详情。管理所授班级学生名单。")

    add_heading_styled(doc, "六、学生操作指南", 2)
    add_para(doc, "查看本班课表。提交教室申请（选择教室、填写目的、选择时间），状态为待审批/已批准/已驳回，待审批可取消。")

    add_heading_styled(doc, "七、智能排课详解", 2)
    add_para(doc, "前提：教师、班级、教室、教材均已录入且教材关联了教师。步骤：选择学期→选择班级→添加课程（教材→总课时/结束周→自动计算周课时）→配置资源（选教室）→执行→查看结果。")
    add_note(doc, "排课失败时可尝试：增加教室数、减少周课时、延长结束周、为教材关联多位备选教师。")

    add_heading_styled(doc, "八、课表查询与导出", 2)
    add_para(doc, "管理员可选班级查询全部课表，教师/学生自动筛选本人/本班。二维表格展示（行=时段，列=周一至五），显示课程名、教师、周次、教室。点击导出课表下载 Excel。")

    add_heading_styled(doc, "九、常见问题", 2)
    faq(doc, "登录提示错误", "确认角色选择正确，联系管理员重置密码。")
    faq(doc, "排课提示未分配教师", "为课程选择教师，或通过教材管理预先关联教师。")
    faq(doc, "课表无数据", "选择正确班级后点击查询（不会自动刷新）。")
    faq(doc, "单周/双周含义", "单=第1、3、5…奇数周上课；双=第2、4、6…偶数周上课；无标记=每周。")

    add_heading_styled(doc, "附录：功能速查表", 2)
    add_table(doc, ["功能", "管理员", "教师", "学生"], [
        ["用户/学生/教师/班级/教室/教材管理", "V", "—", "—"],
        ["智能排课", "V", "—", "—"],
        ["课表查询（全部班级）", "V", "—", "—"],
        ["课表查询（个人/本班）", "—", "V", "V"],
        ["教室申请审批", "V", "—", "—"],
        ["申请教室", "—", "—", "V"],
        ["班级分班", "V", "—", "—"],
        ["管理学生（本班）", "—", "V", "—"],
        ["修改个人资料/密码", "V", "V", "V"],
        ["导出课表 Excel", "V", "V", "V"],
    ])

    doc.save(os.path.join(BASE, "使用说明书.docx"))
    print("使用说明书.docx OK")


if __name__ == "__main__":
    build_install()
    build_manual()
    print("\n两份 Word 文档已全部生成！")
