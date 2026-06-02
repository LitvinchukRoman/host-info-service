FROM tomcat:10.1-jdk21-temurin

# Tomcat 10.1 = Jakarta EE 10 (jakarta.servlet 6.0), сумісно з нашим WAR.
RUN rm -rf /usr/local/tomcat/webapps/*

COPY build/libs/host-info-service.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
