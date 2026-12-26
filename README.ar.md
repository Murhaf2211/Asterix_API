# Asterix API

[English](README.md) · [Deutsch](README.de.md) · [العربية](README.ar.md)

واجهة REST API صغيرة لإدارة شخصيات Asterix، مبنية بـ Java وSpring Boot.
هذا **مشروع تعلّم** من Bootcamp لتعليم Java (2024) — يُظهر بنية نظيفة
Controller / Service / Repository، وحفظ البيانات في MongoDB، واختبارات وحدة (Unit Tests).
ليس نظاماً إنتاجياً، ولا توجد نسخة تجريبية مباشرة (Live Demo)؛ يعمل محلياً.

المشروع API فقط (بدون واجهة ويب)، لذلك تبديل اللغة موجود في ملفات README هذه.

## التقنيات المستخدمة

- Java 21
- Spring Boot 3.3.4 (Spring Web، Spring Data MongoDB)
- MongoDB
- Maven (مع الـ Wrapper)
- JUnit 5 + Mockito للاختبارات

## البنية

| الكلاس | المسؤولية |
| --- | --- |
| `CharacterController` | نقاط نهاية REST تحت `/asterix/characters` |
| `AsterixController` | فهرس صغير للـ API عند `GET /asterix` |
| `CharacterService` | منطق العمل: التحقق من المدخلات ومعالجة عدم الوجود |
| `CharacterRepository` | ‏`MongoRepository` من Spring Data |
| `IdService` | توليد UUID للشخصيات الجديدة |
| `Character` | ‏Java `record` يُحفظ كمستند MongoDB |

## نقاط النهاية (Endpoints)

| الطريقة | المسار | الوصف | النجاح | الأخطاء |
| --- | --- | --- | --- | --- |
| GET | `/asterix` | فهرس الـ API | 200 | – |
| GET | `/asterix/characters` | عرض كل الشخصيات | 200 | – |
| GET | `/asterix/characters/{id}` | جلب شخصية واحدة | 200 | 404 |
| POST | `/asterix/characters` | إنشاء شخصية (يُولَّد الـ ID تلقائياً) | 201 + `Location` | 400 |
| PUT | `/asterix/characters/{id}` | تحديث شخصية (ID الجسم يجب أن يطابق ID المسار) | 200 | 400، 404 |
| DELETE | `/asterix/characters/{id}` | حذف شخصية | 204 | 404 |

شكل الشخصية:

```json
{
  "id": "generated-uuid",
  "name": "Asterix",
  "age": 35,
  "profession": "Krieger"
}
```

التحقق: `name` و`profession` يجب ألا يكونا فارغين، و`age` بين 0 و150.
المدخلات غير الصحيحة ترجع `400` مع رسالة خطأ، مثال: `{"error": "Name must not be blank"}`.
تحديث أو حذف شخصية غير موجودة يرجع `404`.

### أمثلة

```bash
# إنشاء شخصية
curl -i -X POST http://localhost:8080/asterix/characters \
  -H "Content-Type: application/json" \
  -d '{"name":"Asterix","age":35,"profession":"Krieger"}'

# عرض كل الشخصيات
curl http://localhost:8080/asterix/characters

# جلب / تحديث / حذف شخصية واحدة (استبدل <id> بـ ID حقيقي)
curl http://localhost:8080/asterix/characters/<id>

curl -X PUT http://localhost:8080/asterix/characters/<id> \
  -H "Content-Type: application/json" \
  -d '{"id":"<id>","name":"Asterix","age":36,"profession":"Krieger"}'

curl -X DELETE http://localhost:8080/asterix/characters/<id>
```

## التشغيل محلياً

المتطلبات: JDK 21 ونسخة MongoDB.

اتصال قاعدة البيانات يُقرأ من متغير البيئة `MONGODB_URI`.
إذا لم يُضبط، تستخدم الـ API القيمة `mongodb://localhost:27017/asterix_api`،
فتعمل MongoDB المحلية مباشرة.

```bash
# اختياري: تحديد MongoDB الخاصة بك
export MONGODB_URI="mongodb://localhost:27017/asterix_api"

./mvnw spring-boot:run
```

تعمل الـ API بعدها على `http://localhost:8080`.

## الاختبارات

```bash
./mvnw test
```

‏`CharacterServiceTest` يغطي منطق الـ Service (إنشاء، عرض، بحث، تحديث، حذف،
التحقق وحالات عدم الوجود) باستخدام Mockito.
و`CharacterControllerTest` يفحص سلوك HTTP ‏(201 + `Location`، 400، 404)
باستخدام MockMvc المستقل، دون الحاجة لقاعدة بيانات.

## قيود معروفة

- مشروع تعلّم: لا توجد مصادقة (Authentication)، ولا تقسيم صفحات (Pagination)، ولا توثيق OpenAPI/Swagger بعد.
- لا توجد نسخة تجريبية مباشرة — شغّله محلياً كما هو موضح أعلاه.
