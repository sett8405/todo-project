<div dir="rtl">

# مدیریت کارهای روزانه (To Do List)

میان‌ترم عملی درس اصول طراحی نرم‌افزار. برنامه با جاوا نوشته شده، رابط خط فرمان دارد و داده‌ها را در حافظه نگه می‌دارد. با بسته شدن برنامه داده‌ها پاک می‌شوند.

## امکانات

1. ثبت‌نام
2. ورود
3. خروج
4. ایجاد فهرست
5. مشاهده فهرست‌ها
6. حذف فهرست
7. افزودن کار
8. مشاهده کارهای یک فهرست
9. ویرایش کار
10. تغییر وضعیت کار
11. حذف کار
12. مشاهده کارهای عقب‌افتاده

شماره هر گزینه در منوی برنامه همان شماره داستان کاربری است.

## پیش‌نیاز

JDK نسخه ۱۷ یا بالاتر. برنامه به کتابخانه دیگری نیاز ندارد.

## اجرا

دستورها را در پوشه اصلی پروژه اجرا کنید.

</div>

```
javac -encoding UTF-8 -d out -sourcepath src src/todo/app/Main.java
java -cp out todo.app.Main
```

<div dir="rtl">

ساخت فایل jar و اجرای آن:

</div>

```
jar --create --file todo.jar --main-class todo.app.Main -C out todo
java -jar todo.jar
```

<div dir="rtl">

اگر در ویندوز حروف فارسی درست نمایش داده نشدند، پیش از اجرا دستور `chcp 65001` را بزنید یا برنامه را در IntelliJ IDEA اجرا کنید.

## آزمایش رفتار برنامه

کلاس ScenarioTest برای هر داستان کاربری یک سناریو را اجرا می‌کند و خروجی را با خروجی ثبت‌شده از نسخه اولیه مقایسه می‌کند. کلاس LayerTest قرارداد مخزن‌ها، هش رمز و بررسی ورود در سرویس‌ها را آزمایش می‌کند.

</div>

```
javac -encoding UTF-8 -d out-test -sourcepath src test/todo/ScenarioTest.java test/todo/LayerTest.java
java -cp out-test todo.ScenarioTest
java -cp out-test todo.LayerTest
```

<div dir="rtl">

## ساختار پروژه

</div>

```
src/todo/
  app/                 Main: starts the program and connects the layers
  cli/                 menu, input and output
  service/             business rules
  repository/          repository interfaces (contracts)
  repository/memory/   in-memory implementations
  model/               entities and value objects
test/todo/             tests and scenario files
docs/
  domain/              domain stories and domain model (.puml and .png)
  uml/                 UML diagrams (.puml and .png) and uml-diagrams.pdf
  architecture.md      layers, responsibilities and SOLID
  report.pdf           project report
```

<div dir="rtl">

جهت وابستگی لایه‌ها: cli به service و service به واسط‌های repository. توضیح کامل در [architecture.md](docs/architecture.md) آمده است.

فایل‌های اصلی نمودارها با PlantUML نوشته شده‌اند (پسوند puml) و در [plantuml.com](https://www.plantuml.com/plantuml) یا افزونه PlantUML در IntelliJ باز می‌شوند.

</div>
