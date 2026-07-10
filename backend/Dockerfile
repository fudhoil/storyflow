FROM node:20-slim

WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci --omit=dev

COPY src ./src

ENV NODE_ENV=production

# Fly sets PORT at runtime (usually 8080)
EXPOSE 8080

CMD ["npm", "start"]
