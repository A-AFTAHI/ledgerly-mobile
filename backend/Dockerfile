FROM node:20-slim
WORKDIR /app
COPY package.json ./
RUN npm install --no-audit --no-fund
COPY . .
ENV NODE_ENV=production
EXPOSE 4100
CMD ["npx", "tsx", "src/index.ts"]
