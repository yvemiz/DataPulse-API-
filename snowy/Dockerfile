FROM eclipse-temurin:17-jre

# 安装 Python 3 + pip
RUN apt-get update && \
    apt-get install -y python3 python3-pip && \
    ln -s /usr/bin/python3 /usr/bin/python && \
    rm -rf /var/lib/apt/lists/*

# 安装 Python 依赖（阿里云镜像加速）
RUN pip3 install --no-cache-dir -i https://mirrors.aliyun.com/pypi/simple/ pymysql --break-system-packages
RUN pip3 install --no-cache-dir -i https://mirrors.aliyun.com/pypi/simple/ python-dotenv --break-system-packages
RUN pip3 install --no-cache-dir -i https://mirrors.aliyun.com/pypi/simple/ requests --break-system-packages
RUN pip3 install --no-cache-dir -i https://mirrors.aliyun.com/pypi/simple/ langchain langchain-openai openai --break-system-packages

WORKDIR /app
COPY snowy-web-app.jar /app/snowy-web-app.jar
EXPOSE 82
ENTRYPOINT ["java", "-jar", "/app/snowy-web-app.jar", "--spring.profiles.active=prod"]
