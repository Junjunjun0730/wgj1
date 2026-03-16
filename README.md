# 词频统计系统

这是一个基于SpringBoot和Vue的英文文章词频统计系统。

## 项目结构

- `houduan/` - SpringBoot后端项目
- `qianduan/` - Vue前端项目

## 功能特性

- 上传.txt文件进行词频分析
- 实时显示词频统计柱状图
- 历史记录管理
- 支持删除历史记录
- 响应式设计

## 技术栈

### 后端
- SpringBoot 4.0.3
- Java 17
- Spring Web

### 前端
- Vue 3
- Pinia
- ECharts
- Vite

## 快速开始

### 后端启动

```bash
cd houduan
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 前端启动

```bash
cd qianduan
npm install
npm run dev
```

前端服务将在 http://localhost:5173 启动

## API接口

### 1. 上传文件
- **接口**: `POST /word/upload`
- **参数**: file (multipart/form-data)
- **响应**: taskId, fileName, fileSize

### 2. 获取词频分析结果
- **接口**: `GET /word/{taskId}`
- **参数**: sortBy (frequency/word), order (desc/asc), limit (数量限制)
- **响应**: taskId, fileName, totalWords, uniqueWords, wordFrequencies

### 3. 获取历史记录
- **接口**: `GET /word/history`
- **响应**: records[], total

### 4. 删除记录
- **接口**: `DELETE /word/{taskId}`
- **响应**: 成功/失败消息

## 使用说明

1. 点击"上传文件"按钮
2. 选择要分析的.txt文件
3. 系统会自动进行词频统计
4. 在右侧查看词频统计柱状图
5. 在左侧历史记录中可以查看和删除之前的分析记录

## 注意事项

- 文件大小限制：10MB
- 文件格式：仅支持.txt格式
- 文本编码：UTF-8
- 单词定义：按空格、标点符号分割，忽略大小写
