# مدیریت کارها

یک برنامهٔ خط فرمان با جاوا برای مدیریت کارهای شخصی. هر کاربر حساب خودش را می‌سازد، کارهایش را در فهرست‌های جدا با اولویت و مهلت نگه می‌دارد و کارهای عقب‌افتاده را یکجا می‌بیند. داده‌ها فقط در حافظه هستند و با بستن برنامه پاک می‌شوند.

## اجرا

برای اجرا JDK نسخهٔ 17 یا بالاتر و Maven لازم است. برنامه با این دستورها در پوشهٔ پروژه اجرا می‌شود:

```
mvn package
java -jar target/todo-app.jar
```


## ساختار پروژه

```
src/main/java/todo/
  Main.java             startup
  cli/                  command-line interface
  service/              use cases and rules
  repository/           repository interfaces
  repository/memory/    in-memory storage
  model/                entities and value objects
src/test/               behaviour scenarios
docs/domain/            domain stories and domain model
docs/uml/               UML diagrams
docs/architecture.md    architecture notes
docs/report.pdf         report
```
