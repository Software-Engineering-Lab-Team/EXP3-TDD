<details open>
<summary><strong>🇬🇧 English</strong></summary>

### Group Members

**Mahsa Haji Rahimi 401105837**
\
**Farbod Fattahi 402106231**

---

### `libs` Directory
Due to internet access disruptions and restrictions, and the inability of Maven to automatically download dependencies, the test execution platform encountered errors because the required libraries could not be recognized. To work around this issue, the physical dependencies required for running JUnit 5 (including the platform JAR files, execution engine, and test failure reporting tools) were manually downloaded and placed inside the local `libs` directory. This directory was then added to the project structure settings as a reference library directory (JAR Directory), allowing the compilation and test execution processes to run completely independently of the internet.

---

### Initial Project Status
At the beginning of the work, after fully configuring the environment and resolving the dependency-related issues, the entire project was successfully built and all existing initial tests in the system were executed successfully and passed. After achieving this initial stability, the bug analysis process and the TDD cycle were started.
![Passed tests](images/1.png)

---

## Part 1: Bug Discovery and Test Analysis
### Question 1
The defect occurs in the `getTotalWithDiscount` method, where the discount condition was incorrectly written as `>= 100`, causing the exact boundary value of 100 to also receive the 10% discount. Previous tests failed to detect this calculation bug because they did not cover edge cases and used values significantly greater than 100. Edge cases are critical points where logical programming errors commonly occur, and failing to explicitly test them can cause incorrect system behavior at computational boundaries to be mistakenly accepted.

---

### Question 2
#### 1. New Test Code
```java
@Test
public void testDiscountExactlyAtOneHundred_ShouldNotApplyDiscount() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Item1", 50.0);
    cart.addItem("Item2", 50.0);
    assertEquals(100.0, cart.getTotalWithDiscount(), 0.001);
}
```

#### 2. Red Phase (Failed Test Output)
![New failed test output - Red Phase](images/2.png)

#### 3. Changes Made to the Main Code

```java
public double getTotalWithDiscount() {
    double total = getTotal();
    if (total > 100) {
        return total * 0.9;
    }
    return total;
}
```

#### 4. Secondary Red Phase (Failure of the Old Faulty Test)

After correcting the main code, the old project test named `testDiscountAtBoundary_WRONG`, which had an incorrect boundary assumption and expected an output of 90 at the value 100, failed because the corrected code now properly returns 100.
![Failed output of the old faulty test](images/3.png)

#### 5. Fixing the Old Test and Final Green Phase (Successful Test Output)

By changing the Expected value in the old test from 90.0 to 100.0 and correcting its logic, the entire test structure was run again and all tests passed successfully.
![Successful output of all tests - Green Phase](images/4.png)

#### 6. Analysis of the Impact of the Fix on Other Components

This change brought the shopping cart calculation output closer to the actual business logic without damaging the data structures. Correcting the boundary condition ensured that financial behaviors connected to this method in other parts of the system would not encounter errors or regression bugs.

---

### Question 3

Writing tests after implementation significantly increases the risk of forgetting and overlooking important boundary scenarios because of the developer's mental bias toward the existing code. This traditional approach causes tests to become tightly coupled to implementation details; as a result, even small refactorings may cause tests to fail unnecessarily and increase the cost of modifying and maintaining the system. Furthermore, late discovery of logical errors in the final stages makes the processes of tracing, fixing bugs, and integrating libraries more time-consuming and expensive.

---

## Part 2: Test-Driven Development (TDD)
In this section, following the TDD workflow, a new feature is added to the system by implementing the `updateItemPrice(String itemName, int newPrice)` method.

---

#### Red Phase
In the initial project, this function already exists, but it has not been implemented, and the `ShoppingCart` class contains:
```java
public void updateItemPrice(String name, int newPrice) {}
```

With this setup, when the three related tests in the `ShoppingCartTest` file are uncommented and executed, some of them fail as expected.
![Checking update price tests - Red Phase](images/5.png)

#### Green Phase
After reviewing the tests, the code for the target method is implemented with the goal of passing the tests.
```java
public void updateItemPrice(String name, int newPrice) {
        if (newPrice <= 0) {
            return;
        }
        if (items.containsKey(name)) {
            items.put(name, (double) newPrice);
        }
    }
```

In this implementation, no price change occurs for invalid prices or invalid items, while the required update is performed when both inputs are valid.

Afterward, by running the tests again, all tests reach the passing state.
![Checking update price tests - Green Phase](images/6.png)

#### Refactoring Phase
After all tests pass, the code of this class is refactored. During this process, several predefined properties and methods of the `Map` data structure are used to improve the code while preserving its efficiency. Throughout the process, the tests are repeatedly executed to ensure that they continue to pass.

##### Refactoring the `removeItem` Function
Using the following code prevents searching the Map twice.
```java
public boolean removeItem(String name) {
        return items.remove(name) != null;
    }
```

##### Refactoring the `updateItemPrice` Function
In this method, the `replace` capability of the Map is used to avoid unnecessary additional searches in the Map.
```java
public void updateItemPrice(String name, int newPrice) {
        if (newPrice <= 0) {
            return;
        }
        items.replace(name, (double) newPrice);
    }
```

---

### Question 4
In this method, because our focus is on passing the tests, we gain a better and more precise understanding of the system requirements and avoid pursuing secondary goals.

This helps prevent potential errors from occurring. Additionally, by continuously monitoring the behavior of the code through tests during the Green Phase, bugs are discovered immediately and can easily be fixed at the same moment, which increases our confidence in the system. As a result, unlike the previous section, there was no need to search through the code for bugs that had not originally been considered in the tests.

---

### Question 5
- Advantages: In this method, regression bugs are prevented by detecting bugs quickly. It also provides a suitable foundation for code refactoring and reduces the probability of introducing errors as well as the cost of fixing them, resulting in easier maintenance and faster development. In addition, the structural quality of the code improves by preventing unnecessary implementation work.
- Disadvantages: All of the introduced advantages are valid and desirable only when the pre-designed tests have sufficient quality and high accuracy and precisely cover the intended requirements. This increases the initial cost of test development and makes the process of designing the initial tests more time-consuming, since the required level of accuracy must be maintained and no scenario should be overlooked.

---

## Test Coverage Analysis

### Question 6
In this question, the test coverage is analyzed in three phases. First, the existing test coverage is examined and uncovered cases are identified. In the next phase, those cases are tested, and finally, after these changes, the coverage is measured again and compared.

#### Phase 1
In this phase, using the testing tools available in IntelliJ and the JaCoCo test runner, the coverage of the existing tests is examined.
![Checking existing test coverage](images/7.png)

In this section, it can be observed that although all methods of the `ShoppingCart` class are examined, not all of its lines and branches are tested, and their coverage is below 100%. In addition, because no tests have been defined for the other two classes, they have zero coverage.

By further analyzing the code lines and using the JaCoCo helper tool and its line coloring based on whether lines were tested or not, it was determined that invalid inputs for `updateItemPrice` had not been tested, including handling negative and zero prices. Therefore, the corresponding branch does not have full coverage. Also, the branch in `getTotalWithDiscount` where no discount is applied for totals below 100 had not been covered. Edge cases such as an empty shopping cart and a total of 99.99 had also not been tested.

---

### Phase 2

Based on the deficiencies discovered in the first phase, new comprehensive tests focused on edge cases and uncovered branches were designed and added to the three files `ShoppingCartTest`, `ItemTest`, and `MainTest`.

#### 1. Edge Scenarios and Floating-Point Precision Coverage
* **Testing sensitive boundary values ($99.99$ and $100.01$):** To ensure that the 10% discount is applied only to values strictly greater than 100 and to provide resistance against floating-point calculation errors by using a delta of `0.001`.
* **No modification of original data:** Verifying that the discount method does not affect the original values stored in the shopping cart.
* **Special shopping carts:** Implementing tests for a completely empty shopping cart and a cart containing only one item.

#### 2. Structural Scenarios and Method Branches
* **Handling invalid inputs:** Testing zero and negative prices in the `updateItemPrice` method using the `newPrice <= 0` condition.
* **Handling items with duplicate names:** Checking whether the price is overwritten when an item with the same name is added again.
* **Removing and updating nonexistent items:** Covering alternative (`False`) paths in the Map for the `removeItem` and `updateItemPrice` methods.
* **System load test:** Evaluating shopping cart behavior with a large number of items (1000 items).

**Ensuring behavioral correctness during Refactoring:** These tests act as a safety net to ensure that the system behavior remains completely correct if any refactoring is performed on the internal logic.

---

### Phase 3

After running the new tests, the JaCoCo metrics were measured again, resulting in complete project success.
![Checking new test coverage](images/8.png)

#### 1. Analysis of Newly Covered Lines and Branches
* **ShoppingCart class:** The previously unexecuted lines of the update method were covered, and its branches reached 100% coverage from 75% by testing negative/zero paths and removal of nonexistent items.
* **Main class:** All 3 lines of the main execution method, together with the **2 conditional branches of the `for` loop** corresponding to entering and exiting the loop condition `i <= 5`, became fully covered.
* **Item class:** All 5 lines related to the constructor and getter methods of the class, which previously had no coverage, became fully covered.

#### 2. Determining the Most Effective New Tests in Improving Coverage (Statistical Analysis)
The `ShoppingCart` class already had high coverage ($94\%$) from the beginning.

**The most effective tests were the implementations of the `MainTest` and `ItemTest` classes.** These two classes had **absolute 0% coverage** in the first phase and had reduced the total project average to 59% line coverage and 60% branch coverage. By writing tests for these two parts, the overall readiness of the system made a significant jump in both metrics to **100%**. In second place, the test for removing a nonexistent item completed the dedicated coverage of the shopping cart class by covering its final missing branch.

</details>

<details>
<summary><strong>🇮🇷 فارسی</strong></summary>

### اعضای گروه

**مهسا حاجی رحیمی ۴۰۱۱۰۵۸۳۷**
\
**فربد فتاحی ۴۰۲۱۰۶۲۳۱**

---

### پوشه libs
به دلیل اختلال و محدودیت‌های دسترسی به اینترنت و عدم امکان دانلود خودکار وابستگی‌ها توسط مِیون (Maven)، پلتفرم اجرای تست با خطای عدم شناسایی لایبرری‌ها مواجه شد. برای دور زدن این مشکل، وابستگی‌های فیزیکی مورد نیاز برای اجرای JUnit 5 (شامل فایل‌های JAR پلتفرم، موتور اجرا و ابزارهای گزارش‌دهی خطای تست) به صورت دستی دانلود و در دایرکتوری محلی `libs` قرار گرفتند؛ سپس این پوشه به عنوان یک دایرکتوری مرجع لایبرری (JAR Directory) به تنظیمات ساختار پروژه (Project Structure) اضافه شد تا فرآیند کامپایل و اجرای تست‌ها کاملاً مستقل از اینترنت انجام شود.

---

### وضعیت اولیه پروژه
در ابتدای کار، پس از پیکربندی کامل محیط و رفع نواقص مربوط به وابستگی‌ها، کل پروژه با موفقیت بیلد شد و تمام تست‌های اولیه موجود در سیستم با موفقیت اجرا شده و چراغ سبز گرفتند. پس از این پایداری اولیه، فرآیند تحلیل باگ و چرخه TDD آغاز گردید.
![تست های پاس شده](images/1.png)

---

## بخش ۱: کشف باگ و تحلیل تست
### سوال ۱
نقص در متد `getTotalWithDiscount` رخ می‌دهد؛ جایی که شرط تخفیف به اشتباه `>= 100` نوشته شده و مرز دقیق ۱۰۰ را هم مشمول تخفیف ۱۰ درصدی کرده است. تست‌های قبلی به دلیل عدم پوشش حالت‌های لبه (Edge Cases) و استفاده از مبالغ بسیار بالاتر، این باگ محاسباتی پنهان را کشف نکردند. حالت‌های لبه، نقاط بحرانی خطاهای منطقی برنامه‌نویسان هستند که عدم تست اختصاصی آن‌ها، باعث تایید رفتارهای اشتباه سیستم در مرزهای محاسباتی می‌شود.

---

### سوال ۲ 
#### ۱. کد تست جدید 
```java
@Test
public void testDiscountExactlyAtOneHundred_ShouldNotApplyDiscount() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Item1", 50.0);
    cart.addItem("Item2", 50.0);
    assertEquals(100.0, cart.getTotalWithDiscount(), 0.001);
}

```

#### ۲. فاز قرمز (خروجی تست شکست‌خورده)
![خروجی تست جدید شکست خورده - فاز قرمز](images/2.png)



#### ۳. اصلاحات انجام شده در کد اصلی

```java
public double getTotalWithDiscount() {
    double total = getTotal();
    if (total > 100) {
        return total * 0.9;
    }
    return total;
}

```

#### ۴. فاز قرمز ثانویه (شکست تست قدیمیِ معیوب)

پس از اصلاح کد اصلی، تست قدیمی پروژه به نام `testDiscountAtBoundary_WRONG` که فرضیه مرزی اشتباهی داشت (انتظار خروجی ۹۰ در مرز ۱۰۰) شکست خورد، چرا که کد اصلاح‌شده اکنون به درستی مقدار ۱۰۰ را برمی‌گرداند.
![خروجی شکست تست قدیمی معیوب](images/3.png)

#### ۵. اصلاح تست قدیمی و فاز سبز نهایی (خروجی موفقیت‌آمیز تست‌ها)

با تغییر مقدار Expected در تست قدیمی از ۹۰.۰ به ۱۰۰.۰ و تصحیح منطق آن، مجدداً کل ساختار تست ران شد و تمام تست‌ها به صورت یکپارچه سبز شدند.
![خروجی موفقیت آمیز تمام تست ها - فاز سبز](images/4.png)
#### ۶. تحلیل تأثیر اصلاح بر سایر کامپوننت‌ها

این تغییر بدون آسیب زدن به ساختار داده‌ها، خروجی محاسباتی سبد خرید را به منطق واقعی بیزینس نزدیک کرد. اصلاح شرط مرزی، تضمین نمود که رفتارهای مالی متصل به این متد در سایر بخش‌های سیستم دچار خطا و بازگشت باگ نشوند.

---

### سوال ۳

نوشتن تست پس از پیاده‌سازی، به دلیل سوگیری ذهنی توسعه‌دهنده نسبت به کدهای موجود، ریسک فراموشی و از قلم افتادن سناریوهای مرزی مهم را به شدت افزایش می‌دهد. این رویکرد سنتی باعث اتصال شدید تست‌ها به جزئیات پیاده‌سازی (Tight Coupling) می‌شود؛ در نتیجه با کوچک‌ترین بازآرایی (Refactoring)، تست‌ها بی‌دلیل شکست می‌خورند و هزینه تغییر و نگهداری سیستم بالا می‌رود. همچنین کشف دیرهنگام خطاهای منطقی در مراحل نهایی، فرآیند ردیابی، رفع باگ و یکپارچه‌سازی لایبرری‌ها را زمان‌بر و پرهزینه می‌کند.

---

## بخش 2: توسعه مبتنی بر تست (TDD)
در این قسمت مطابق گردش کار TDD یک ویژگی جدید با افزودن متد `updateItemPrice (String itemName, int newPrice)` را به سیستم اضافه می کنیم.

---

#### فاز قرمز
در پروژه اولیه این تابع وجود دارد و صرفا داخل آن پیاده سازی انجام نشده و در کلاس `ShoppingCart` داریم:
```java
        public void updateItemPrice(String name, int newPrice) {}
```
با این اوصاف وقتی سه تست مربوط به آن را در فایل `ShoppingCartTest` را از حالت کامنت خارج کرده و اجرا می کنیم، مطابق انتظار بخشی از آن ها رد می شوند.
![بررسی تست های مربوط به update قیمت - فاز قرمز](images/5.png)

#### فاز سبز
بعد از بررسی تست ها با هدف پاس کردن تست ها کد مربوط به متد مورد نظر را تولید می کنیم.
```java
public void updateItemPrice(String name, int newPrice) {
        if (newPrice <= 0) {
            return;
        }
        if (items.containsKey(name)) {
            items.put(name, (double) newPrice);
        }
    }
```
در این پیاده سازی برای قیمت های نامعتبر و اجناس نامعتبر تغییر قیمتی رخ نمی دهد و در صورت معتبر بودن هر دو تغییر لازم صورت می گیرد.
پس از این با اجرای مجدد تست ها به حالت پذیرش همه تست ها می رسیم.
![بررسی تست های مربوط به update قیمت - فاز سبز](images/6.png)

#### فاز بازآرایی
در ادامه بعد از پاس شدن همه تست ها به بازآرایی (refactor) کردن کد های این کلاس می پردازیم. در این پروسه از تعدادی از خواص و متد های از پیش تعریف شده برای داده ساختار map استفاده می کنیم تا با حفظ کارایی کد آن را بهبود بدهیم. در طول این پروسه تست ها را اجرا می کنیم تا از پاس شدن مجدد آن ها اطمینان داشته باشیم.

##### بازآرایی تابع `removeItem`
با استفاده از کد زیر از 2 بار سرچ کردن در Map جلوگیری می کنیم.
```java
public boolean removeItem(String name) {
        return items.remove(name) != null;
    }

```

##### بازآرایی تابع `updateItemPrice`
در این متد هم با استفاده از قابلیت replace در map از سرچ های اضافه روی map جلوگیری می کنیم.
```java
public void updateItemPrice(String name, int newPrice) {
        if (newPrice <= 0) {
            return;
        }
        items.replace(name, (double) newPrice);
    }

```

---

### سوال 4
در این روش چون تمرکز ما روی پاس شدن تست ها است، درک بهتر و دقیق تری از نیازمندی سیستم داریم و از دنبال کردن اهداف جانبی جلوگیری می کنیم.
این امر باعث می شود که از پیش آمدن خطا های احتمالی جلوگیری شود. همچنین با بررسی لحظه به لحظه عملکرد کد در تست ها در فاز سبز باگ ها بلافاصله پیدا می شدند و در همان لحظه به راحتی رفع می شدند و این باعث شد که اطمینان ما به سیستم بیشتر شود. در نتیجه مشابه بخش قبل احتیاجی نبود که در کد دنبال باگ هایی بگردیم که اصلا در تست ها به آن ها در ابتدا توجهی نشده بود.

---

### سوال 5
- مزایا: در این روش با کشف سریع باگ ها از رخ دادن باگ های رگرسیون جلوگیری می شود. همچنین بستر مناسبی برای بازآرایی کد فراهم می شود و احتمال ایجاد خطا و هزینه برطرف کردن آن کمتر می شود (نگهداری راحت تر و توسعه سریع تر). علاوه بر این کیفیت ساختاری کد نیز با جلوگیری از اضافه کاری بهبود پیدا می کند.
- معایب: تمام مزایای معرفی شده در صورتی معتبر و مطلوب ما هستند که تست های از پیش طراحی شده کیفیت مناسب و دقت بالایی داشته باشند و دقیقا نیازمندی مورد نظر را در بر گرفته باشند. این امر باعث می شود که هزینه تست نویسی اولیه بالاتر برود و همچنین این پروسه طراحی تست های اولیه را زمان بر تر کند تا دقت مورد نظر در تست ها برقرار باشد و سناریویی جا نیفتاده باشد.

---

## تحلیل پوشش تست

### سوال 6
در این سوال در سه فاز ابتدا پوشش تست ها را بررسی کرده و موارد عدم پوشش را مشخص می کنیم و در فاز بعد آن ها را مورد تست قرا می دهیم و در نهایت بعد از این تغییرات پوشش را مجددا مشاهده کرده و مقایسه می کنیم.

#### فاز 1
در این فاز به کمک ابزار های تست موجود در IntelliJ و اجرا کننده تست JaCoCo پوشش تست های موجود را بررسی می کنیم.
![بررسی پوشش تست های موجود](images/7.png)
 
در این قسمت مشاهده می شود که در عین این که تمام متد های کلاس `ShoppingCart`بررسی می شوند، تمام خط ها و برنچ های آن بررسی نشده اند و پوشش در آن ها کمتر از 100 درصد است. همچنین به دلیل عدم تعریف تست برای دو کلاس دیگر آن ها نیز پوشش صفر دارند.
 در ادامه با تحلیل خط های کد و استفاده از ابزار کمکی JaCoCO و رنگ بندی خطوط کد بر اساس تست شدن/نشدن، مشخص شد که ورودی های نامعتبر قسمت برای `updateItemPrice` تست نشده اند (کنترل قیمت های منفی و صفر). بنابراین انشعاب مربوط به آن پوشش کامل ندارد. همچنین انشعاب اعمال نشدن تخفیف برای مجموع مبالغ کمتر از 100 نیز در متد `getTotalWithDiscount` پوشش داده نشده است. همچنین حالت های لبه ای مانند سبد خرید خالی و مجموع 99.99 نیز بررسی نشده اند.

---

### فاز ۲ 

با توجه به نقص‌های کشف‌شده در فاز اول، تست‌های جامع جدیدی متمرکز بر سناریوهای لبه و انشعاب‌های تاریک طراحی و به سه فایل `ShoppingCartTest`، `ItemTest` و `MainTest` اضافه شدند.

#### ۱. سناریوهای لبه و پوشش اعشاری (Floating-point precision)
* **تست مبالغ مرزی حساس ($99.99$ و $100.01$):** برای اطمینان از اعمال تخفیف ۱۰ درصدی صرفاً برای مبالغ اکیداً بزرگتر از ۱۰۰ و مقاومت در برابر خطاهای محاسبات اعشاری پردازنده (با اعمال دلتای `0.001`).
* **عدم تغییر دیتای اصلی:** تأیید اینکه متد تخفیف روی مقادیر اصلی ذخیره‌شده در سبد خرید اثری نمی‌گذارد.
* **سبدهای خاص:** پیاده‌سازی تست برای سناریوی سبد خرید کاملاً خالی و سبد حاوی تنها یک کالا.

#### ۲. سناریوهای ساختاری و انشعاب‌های متدها
* **کنترل ورودی‌های نامعتبر:** تست ارسال قیمت صفر و منفی در متد `updateItemPrice` (شرط `newPrice <= 0`).
* **مدیریت کالاهای هم‌نام:** بررسی اوررایت شدن قیمت در صورت ثبت نام تکراری.
* **حذف و به‌روزرسانی کالای ناموجود:** پوشش دادن مسیرهای جایگزین (False) در مپ برای تکمیل انشعاب‌های متدهای `removeItem` و `updateItemPrice`.
* **تست بار سیستم:** بررسی عملکرد سبد خرید با تعداد زیاد کالا (۱۰۰۰ آیتم).

**تضمین صحت رفتار در بازآرایی (Refactoring):** این تست‌ها به عنوان یک تور امنیتی عمل می‌کنند تا در صورت هرگونه بازآرایی در منطق داخلی سیستم، صحت عملکرد آن کاملاً حفظ شود.

---

### فاز ۳ 

پس از اجرای تست‌های جدید، معیارهای JaCoCo مجدداً اندازه‌گیری شد که منجر به موفقیت کامل پروژه گردید.
![بررسی پوشش تست های جدید](images/8.png)
#### ۱. تحلیل  خطوط و انشعاب‌های جدید پوشش‌داده‌شده
* **کلاس ShoppingCart:** خطوط ران‌نشده متد به‌روزرسانی پُر شد و انشعاب‌های آن با پوشش مسیرهای منفی/صفر و حذف کالای ناموجود، از ۷۵٪  به ۱۰۰٪ رسید.
* **کلاس Main:** تمام ۳ خط متد اجرایی اصلی سیستم به همراه **۲ انشعاب شرطی حلقه `for`** (شرط ورود و خروج حلقه `i <= 5`) کاملاً سبز شدند.
* **کلاس Item:** تمام ۵ خط مربوط به متد سازنده و گترهای کلاس که سابقاً خالی بودند، تحت پوشش کامل درآمدند.

#### ۲. تعیین مؤثرترین تست جدید در بهبود پوشش (تحلیل آماری)
 کلاس `ShoppingCart` از ابتدا پوشش بالایی ($94\%$) داشت.

**مؤثرترین تست‌ها، پیاده‌سازی کلاس‌های تست `MainTest` و `ItemTest` بودند.** این دو کلاس در فاز اول پوشش **۰٪ مطلق** داشتند و معدل کل پروژه را در بخش خطوط به ۵۹٪ و در بخش انشعاب‌ها به ۶۰٪ کاهش داده بودند. با نوشتن تست برای این دو بخش، آمادگی کل سیستم با یک جهش بزرگ در هر دو متریک به **۱۰۰٪** رسید. در مرتبه دوم، تست حذف کالای ناموجود با پر کردن آخرین انشعاب مفقود سبد خرید، کاورج اختصاصی آن کلاس را تکمیل کرد.

</details>
