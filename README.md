# RabbitMQ

# Autores
**Diego Alejandro Gil Otálora** Cod:202222152<br>
**Julian David Bocanegra Segura** Cod: 202220214  
Universidad Pedagógica y Tecnológica de Colombia  
Ingeniería de Sistemas y Computación - Sistemas Distribuidos  
Tunja, 2025 


## Levantamos RabbitMQ con docker

![alt text](image.png)

Accedemos al panel de RabbitMQ para comprobar

- Usuario: `guest`
- password: `guest`

![alt text](image-2.png)

## Ejecutamos el proyecto

- Ejecutamos `mvn package` desde la raiz del proyecto
![alt text](image-3.png)

- Ejecutamos el Worker con `mvn exec:java -Dexec.mainClass="co.edu.uptc.Worker`

![alt text](image-4.png)
![alt text](image-5.png)

- Ejecutamos el Producer con `mvn exec:java -Dexec.mainClass="co.edu.uptc.Producer`

![alt text](image-6.png)

y verificamos en `Worker`

![alt text](image-7.png)


### Prueba de Tolerancia a fallos

Iniciamos 2 `workers` y posteriormente el `Producer`
![alt text](image-8.png)

(Se observa que si damos `CTRL`+`C` en el segundo `worker` (para matarlo), el primer worker asume la tarea que el segundo worker no pudo completar, en este caso la tarea numero 3).



## Reflexion final

El sistema funciona con un productor que envía tareas a una cola durable en RabbitMQ, donde cada mensaje se guarda de forma persistente para no perderse. 

Los workers consumen esas tareas con ACK manual, lo que garantiza que solo se marquen como completadas si realmente fueron recibidas y procesadas.

Si un worker falla, la tarea se reentrega automáticamente a otro. Además, con prefetch=1 se asegura un reparto justo de la carga, evitando que un solo worker reciba más tareas de las que puede manejar