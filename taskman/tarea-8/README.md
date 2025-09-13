# 📌 Gestor de Proyectos y Tareas

Aplicación web con **JSF/PrimeFaces y CDI** para administrar proyectos y tareas.

## 🚀 Funcionalidades
- CRUD de proyectos y tareas  
- Filtros por estado, propietario y prioridad  
- Validaciones (nombres únicos, fechas válidas)  
- Resaltado de tareas vencidas (AJAX sin recarga)  

## 🛠️ Tecnologías
JDK 21 · Jakarta EE 10 · JSF 4 · PrimeFaces 15 · CDI 4 · WildFly 30+ · Maven  

## 🏗️ Arquitectura
- Repository → manejo de datos en memoria  
- Service → lógica de negocio  
- Controller → controladores JSF  
- Validators → reglas personalizadas  

## ▶️ Ejecución
```bash
git clone <url>
mvn clean compile
mvn wildfly:deploy
http://localhost:8080/todo-list/
