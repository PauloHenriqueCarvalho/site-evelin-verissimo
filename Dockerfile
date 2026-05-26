FROM tomcat:9.0-jdk8-temurin AS build

WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends ant \
    && rm -rf /var/lib/apt/lists/*

COPY . .

RUN printf '%s\n' \
    'j2ee.server.home=/usr/local/tomcat' \
    'j2ee.server.middleware=/usr/local/tomcat' \
    'j2ee.platform.classpath=/usr/local/tomcat/lib/servlet-api.jar:/usr/local/tomcat/lib/jsp-api.jar:/usr/local/tomcat/lib/el-api.jar:/usr/local/tomcat/lib/websocket-api.jar' \
    'libs.javaee-endorsed-api-7.0.classpath=' \
    > /tmp/netbeans-docker.properties \
    && ant -Duser.properties.file=/tmp/netbeans-docker.properties clean dist

FROM tomcat:9.0-jdk8-temurin

ENV DB_URL="" \
    DB_USER="" \
    DB_PASSWORD="" \
    DB_DRIVER="com.mysql.cj.jdbc.Driver"

RUN rm -rf /usr/local/tomcat/webapps/*

COPY --from=build /app/dist/ProjetoFinalWeb.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

CMD ["catalina.sh", "run"]
