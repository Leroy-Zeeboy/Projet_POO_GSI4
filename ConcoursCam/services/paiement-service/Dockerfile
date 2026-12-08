# Image qui lance le jar déjà construit (mvn package), sans relancer Maven dans l'image.
FROM eclipse-temurin:21-jre
WORKDIR /app

# 12a : le jar construit par Maven, copié sous le nom app.jar
COPY target/paiement-service-0.1.0-SNAPSHOT.jar app.jar

# 12b : ne pas lancer l'application en root
RUN groupadd --system app && useradd --system --gid app app
USER app

# 12c : port du service
EXPOSE 8083

# 12d : lancement. Les adresses et mots de passe viennent des variables d'environnement
# (ex. SPRING_DATASOURCE_URL, SPRING_KAFKA_BOOTSTRAP_SERVERS), jamais écrits ici.
ENTRYPOINT ["java", "-jar", "app.jar"]
