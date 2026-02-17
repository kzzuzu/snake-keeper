# 建構階段
FROM node:20-alpine AS build
WORKDIR /app

# 複製 package.json 和 package-lock.json
COPY frontend/package*.json ./
RUN npm ci

# 複製原始碼並建構
COPY frontend/ ./
RUN npm run build

# 執行階段 - 使用 nginx 提供靜態檔案
FROM nginx:alpine
WORKDIR /usr/share/nginx/html

# 刪除 nginx 預設檔案
RUN rm -rf ./*

# 從建構階段複製建構好的檔案
COPY --from=build /app/dist ./

# 複製 nginx 設定（從建構階段複製）
COPY --from=build /app/nginx.conf /etc/nginx/conf.d/default.conf

# 暴露 port
EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]