# ============ 階段 1：建置（Node，產出靜態檔） ============
FROM node:20-alpine AS build
WORKDIR /build

# 先裝依賴（package*.json 沒變就用快取）
COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build

# ============ 階段 2：執行（nginx 提供靜態檔 + 反向代理到後端） ============
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist /usr/share/nginx/html
EXPOSE 80
