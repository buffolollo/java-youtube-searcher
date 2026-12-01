echo "pulisce le build precedenti, compila i tuoi file .java e crea un file .jar"
mvn clean package
echo "pacchettizzazione e poi installa il .jar risultante nel tuo repository Maven locale"
mvn clean install
