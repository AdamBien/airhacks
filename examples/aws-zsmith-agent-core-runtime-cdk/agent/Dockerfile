FROM public.ecr.aws/amazoncorretto/amazoncorretto:25
WORKDIR /agent
COPY app.properties /agent/app.properties
COPY target/agent.jar /agent/agent.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/agent/agent.jar"]
