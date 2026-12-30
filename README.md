# MishMash – קוד הרובוט (FTC)

Official robot code for FIRST Tech Challenge Team MishMash #12016 for the 2026–2027 BIOBUZZ season.

מאגר הקוד הרשמי של קבוצת **MishMash #12016** בתחרות **FIRST Tech Challenge (FTC)**.
המטרה: קוד ברמה גבוהה, אמין וקריא, שמתאים לקבוצה ששואפת לאליפות העולם – ושהתלמידים מבינים כל שורה בו.

> המסמך הזה הוא "הזיכרון" של הפרויקט. כל החלטה, שינוי וצעד הבא נרשמים כאן,
> כך שכל אדם – או כל חשבון Claude – יכול להמשיך את העבודה מאותה נקודה בדיוק.

---

## תוכן עניינים

1. [על הפרויקט](#1-על-הפרויקט)
2. [כללי עבודה עם Claude](#2-כללי-עבודה-עם-claude)
3. [מצב נוכחי](#3-מצב-נוכחי)
4. [החלטות טכניות](#4-החלטות-טכניות)
5. [סיכום המשחק – BioBuzz](#5-סיכום-המשחק--biobuzz)
6. [הרובוט והמנגנונים](#6-הרובוט-והמנגנונים)
7. [ארכיטקטורה](#7-ארכיטקטורה)
8. [מפת חומרה](#8-מפת-חומרה)
9. [התקנה, בנייה וצריבה לרובוט](#9-התקנה-בנייה-וצריבה-לרובוט)
10. [תהליך עבודה בגיט](#10-תהליך-עבודה-בגיט)
11. [יומן שינויים](#11-יומן-שינויים)
12. [מעבר בין חשבונות Claude](#12-מעבר-בין-חשבונות-claude)

---

## 1. על הפרויקט

| נושא | פרטים |
|---|---|
| קבוצה | MishMash #12016 |
| תחרות | FIRST Tech Challenge (FTC) |
| עונה | **BioBuzz** |
| מטרה | רמה תחרותית גבוהה – שאיפה לאליפות העולם |
| תפקיד Claude | מנטור תכנה: כותב את רוב הקוד ומסביר כל שינוי כך שהתלמידים יבינו |
| רמת התלמידים | **חדשים לגמרי בתכנות**, אבל שולטים היטב ב-Road Runner |

---

## 2. כללי עבודה עם Claude

הכללים האלה מחייבים בכל שיחה, מכל חשבון. הם מופיעים גם בקובץ [`CLAUDE.md`](CLAUDE.md), ש-Claude קורא אוטומטית.

1. **להבין לפני שמשנים.** Claude לא משנה קוד לפני שהוא מבין בדיוק מה המנטור או התלמיד מבקש. אם משהו לא ברור – הוא שואל. מותר ורצוי לשאול הרבה שאלות.
2. **להסביר כל שינוי.** אחרי כל שינוי Claude מפרט:
   - **איפה** – שם הקובץ ומיקום מדויק (מחלקה / פונקציה / שורות).
   - **מה** – מה היה לפני ומה יש עכשיו.
   - **למה** – הסיבה לשינוי.
3. **הסברים למתחילים.** התלמידים חדשים בתכנות, לכן ההסברים כוללים גם את מושגי Java הבסיסיים (מחלקה, משתנה, פונקציה, `if`, לולאה וכו') ולא רק את הלוגיקה.
4. **לעבוד רק דרך הגיטהאב.** כל הקוד נמצא במאגר של הקבוצה: `MishMash-12016/Biobuzz-2027-main`. המאגר הישן `Meitartz1/MishMash-Code` הוא ארכיון.
5. **ענף + Pull Request לכל שינוי.** אף פעם לא דוחפים ישירות ל-`main`, וממזגים רק אחרי בקשה מפורשת לכל PR. פרטים בסעיף 10.
6. **לתעד ב-README.** כל שינוי משמעותי מעדכן את המסמך הזה (מצב נוכחי, החלטות, יומן שינויים) באותו PR עם הקוד.
7. **אפיון משותף.** את מה שיהיה בתכנה ואת הארכיטקטורה מגדירים יחד עם המנטור והתלמידים – Claude מציע ומנמק, הצוות מחליט.
8. **שפה.** הסברים, תיעוד והערות בקוד – בעברית. שמות קבצים, מחלקות, משתנים ופקודות – באנגלית.
9. **לא נוגעים בספריות חיצוניות – בשום אופן.** Claude משנה רק את המחלקות שלנו. אם נראה שהפתרון דורש שינוי בקובץ חיצוני, Claude עוצר, מסביר את הבעיה ומחפש פתרון בתוך המחלקות שלנו.

   | מותר לשנות (שלנו) | אסור לשנות (חיצוני) |
   |---|---|
   | `Robot.java`, `RobotConstants.java` | Road Runner: כל התיקייה `roadrunner/`, כולל `messages/` ו-`tuning/` |
   | `subsystems/` | ה-SDK של FTC: כל התיקייה `FtcRobotController/` |
   | `opmodes/`, `util/` | הגדרות הבנייה וגרסאות הספריות: קובצי `*.gradle`, `gradle/`, `libs/`, `TeamCode/lib/` |
   | `README.md`, `CLAUDE.md` | |

   ערכי הכיול של Road Runner וה-Pinpoint (`PARAMS`, שמות וכיווני מנועי ההנעה) נמצאים בתוך הקבצים החיצוניים. לכן הצוות מעדכן אותם, ידנית, אחרי כיול. Claude ישנה שם רק באישור מפורש לשינוי אחד מסוים. החריגות שאושרו: העברת הקבצים ל-`roadrunner/`, כיווני מנועי ההנעה, וכיוון הפוד המקביל של ה-Pinpoint.
10. **מהקוד הישן רק ערכים.** מ-`MishMash-12016/Biobuzz-2027Base` לוקחים שמות, כיולים ומיקומים, אף פעם לא לוגיקה.
11. **תיקייה ומחלקת `Constants` לכל מערכת.** כל מספר, שם וכיוון נמצאים שם, ולא בתוך הלוגיקה.
12. **לא נוגעים בשלט באוטונומי אחרי INIT**, ולא מזיזים כלום ב-INIT של TeleOp (G403).
13. **`CODE_VERSION`** ב-`MainTeleOp` מתעדכן בכל שינוי שעולה לרובוט.

---

## 3. מצב נוכחי

**שלב: שלד קוד עם הערכים של הרובוט הנוכחי.** השמות ב-config, כיול Road Runner, Pinpoint ו-Limelight,
כיווני המנועים, מיקומי הסרבואים וערכי השוטר הועתקו מהקוד הקודם של הקבוצה
(`MishMash-12016/Biobuzz-2027Base`). הקוד עובר קומפילציה. **על הרובוט נבדקו:** כיווני הגלגלים, זוויות הצריח ביד, ונסיעה ישר קדימה עם Pinpoint. השאר עוד לא אושר.

**בעיה פתוחה (2026-12-29):** בזמן נסיעה המיקום והצריח קופאים לכמה שניות, והנורה של ה-Pinpoint נהיית כתומה. כתום = פוד Y לא מזוהה (כחול = פוד X, סגול = שניהם, אדום = עולה או מכייל, ירוק = תקין). כשהמצב לא `READY`, Road Runner מקפיא את כל המיקום. לבדוק כבל, תקעים, ומתכת שנוגעת ב-Pinpoint. עד שיתוקן: SHARE בפינה אחרי כל הבהוב.

**הצעד הבא:**
1. להוריד את הקוד לרובוט ולבדוק כל מנגנון בנפרד ב-TeleOp, בזהירות.
2. לבדוק שהמיקום מה-Pinpoint נכון (`roadrunner/tuning` → `LocalizationTest`).
3. לכוונן ערכים ב-FTC Dashboard לפי הצורך.

### שאלות פתוחות

- [ ] טבלת חומרה: שמות ב-Robot Configuration ופורטים (סעיף 8)
- [ ] זווית התקנת ה-Limelight – האם הוא רואה את ה-AprilTags שפונים כלפי מטה?
- [ ] האם יש חיישן לספירת כדורים (נדרש בגלל G407 – מקסימום 4)?
- [ ] Flower (**לא מותקן כרגע**, כבוי ב-`FLOWER_INSTALLED`): האם לסרבו יש רק שני מצבים (למעלה/למטה)? (הקוד מניח שכן)
- [ ] אוטונומי: לבדוק על המגרש את ההחלטה לפי המצלמה (`MainAuto` – `IfAction` ו-`WaitUntilAction`)
- [ ] אוטונומי: מסלול `BlueOneTipAndPark` מהקוד הקודם סומן "not updated" ולא הועבר – `ONE_TIP_AND_PARK` מבוסס על הגרסה האדומה, לשתי הבריתות
- [ ] **למדוד את הרובוט כולל פגושים** ולעדכן `ROBOT_LENGTH_INCHES` ו-`ROBOT_WIDTH_INCHES` ב-`DrivetrainConstants` (כרגע 18 על 18 זמני). בלי זה האיפוס בפינה לא מדויק
- [ ] TeleOp: לבדוק את OPTIONS (כיוון בלבד) ו-SHARE (איפוס כללי)
- [ ] TeleOp: הצריח מכוון ל-CELL **הקרוב** (החלטת הצוות), גם אם הוא לא זה שפונה למעלה
- [ ] `SHOT_TABLE` מולאה ב-4 מדידות (27.6 עד 58.1 אינץ'). לבדוק שוב את 27.6, שיצאה מהירה יותר מ-35.3, ולהוסיף מדידות בין 41 ל-58 ומעבר ל-58. אם מידות הרובוט ב-`DrivetrainConstants` ישתנו, למדוד מחדש
- [ ] אוטונומי: לבדוק על הרובוט את הירי במהירות לפי מרחק. המהירויות ירדו מ-1650–1680 לכ-1300–1440, לפי `SHOT_TABLE`
- [ ] **צריח:** אחרי השינוי המכני – לוודא ביד ב-`Turret Test` שסיבוב נגד כיוון השעון מגדיל את הזווית, ושאין מעצור או כבל שנמתח לפני 180° בכל צד. רק אז להפעיל מנוע, ואחר כך את המעקב ב-`Main TeleOp`. לאשר על הרובוט את ערכי הבקר החדשים (P 0.025, D 0.0015, S 0.10, כוח מרבי 0.6), שנבחרו בסימולציה
- [ ] **צריח:** לוודא שציר הצריח עדיין 48 מ"מ מאחורי מרכז הרובוט (`TURRET_FORWARD_INCHES`)
- [ ] **איסוף והובלה:** לוודא ש-RB מכניס כדורים ו-LB מוציא, אחרי היפוך הכיוונים
- [ ] **הנעה:** לוודא את כיווני ארבעת הגלגלים עם `MecanumMotorDirectionDebugger`, כשהרובוט מורם. אם יחס התמסורת או הגלגלים השתנו, לכייל מחדש את Road Runner (kS, kV, kA) לפני אוטונומי
- [ ] **Pinpoint:** אחרי SHARE בפינה, לוודא ש-`y` עולה בנסיעה לכיוון האיסוף, ש-`x` יורד בנסיעה אל תוך המגרש, ושהמיקום כמעט לא זז בסיבוב במקום. `parYTicks` ו-`perpXTicks` הם כרגע 0, כלומר הקוד מניח שהפודים על קווי האמצע של הרובוט. למדוד: פוד X כמה ימינה או שמאלה מהמרכז, פוד Y כמה קדימה או אחורה
- [ ] **צריח:** לוודא שהכדורים יוצאים בדיוק לכיוון שהצריח פונה אליו. אם יש סטייה קבועה: `AIM_OFFSET_DEGREES` ב-`HiveAimConstants`
- [ ] **הוד – שלב 2:** להריץ `Hood Test` ולמדוד את מיקומי הסרבו ב-43° וב-73°, ולבדוק שבאמצע מתקבל 58°. אחר כך להוסיף ל-`Hood` המרה ממעלות למיקום
- [ ] **האוטונומיים עדיין לא מכוונים את הצריח.** המסלולים בנויים לירי מהגב, וזה תואם ל-0 החדש, אבל הצריח רק נשאר בבלימה ולא מוחזק על ידי הבקר. לבדוק על המגרש לפני שסומכים עליהם
- [ ] **אוטונומי:** המסלולים `TWO_TIP_AND_PARK` ו-`ONE_TIP_AND_PARK` עדיין נוסעים ל-FLOWER, למרות שהמנגנון לא מותקן. להחליט אם לקצר אותם
- [ ] שוטר במנוע אחד: לוודא שם וכיוון (`SHOOTER_MOTOR`, `SHOOTER_DIRECTION`), לבדוק שהוא מגיע למהירות, ולכוונן שוב את ה-PIDF

---

## 4. החלטות טכניות

כל החלטה נרשמת עם הסיבה שלה, כדי שגם מי שמצטרף בהמשך יבין למה בחרנו כך.

| נושא | החלטה | סיבה |
|---|---|---|
| שפת התיעוד | עברית | התלמידים הם הקוראים העיקריים |
| מיקום הקוד | GitHub: `MishMash-12016/Biobuzz-2027-main` (מ-2026-12-30, לפני כן `Meitartz1/MishMash-Code`) | המאגר שייך לקבוצה ולא לחשבון פרטי; מקור אמת יחיד |
| תהליך גיט | ענף + Pull Request לכל שינוי | `main` תמיד תקין; כל שינוי נבדק לפני כניסה; ההסבר נשמר ליד הקוד |
| שפת תכנות | Java | רוב החומר והדוגמאות ב-FTC הם ב-Java |
| סביבת פיתוח | Android Studio | סביבה מלאה: השלמה אוטומטית, דיבאג, עבודה עם גיט |
| הנעה | Mecanum | החלטת חומרה של הקבוצה |
| מדידת מיקום | goBILDA Pinpoint | החלטת חומרה של הקבוצה; נתמך ישירות ב-Road Runner |
| ניווט אוטונומי | Road Runner 1.0 | התלמידים כבר שולטים בו |
| FTC SDK | 12.0 (מ-`FIRST-Tech-Challenge/FtcRobotController`) | הגרסה העדכנית לעונה |
| בסיס הפרויקט | SDK רשמי + קבצי Road Runner מ-`road-runner-quickstart` | ה-quickstart עדיין על SDK 11, לכן לקחנו ממנו רק את קבצי Road Runner: `MecanumDrive`, Localizer ל-Pinpoint ו-OpModes לכיול |
| ספריית מבנה | ללא ספרייה – Road Runner Actions + מחלקות Subsystem שכתבנו בעצמנו | שיטה אחת בלבד (Actions) במקום שתיים; התלמידים רואים כל שורה; אפשר לעבור ל-SolversLib בהמשך אם יהיה צורך |
| כלי כיול | FTC Dashboard (כלול ב-quickstart) | כיול PIDF של השוטר וגרפים בזמן אמת מהמחשב |
| מצלמה | Limelight 3A דרך המחלקה `Limelight3A` שב-SDK | נתמך ישירות, אין צורך בספרייה |
| נהיגה ב-TeleOp | Field-Centric | "קדימה" בסטיק תמיד מרחיק מהנהג – קל יותר לנהוג; ה-Pinpoint נותן זווית מדויקת |
| נהגים | שניים; מיפוי הכפתורים **זהה ל-TeleOp הקודם** (ראו סעיף 7) | הנהגים כבר מכירים אותו – יישור קו בין הקוד הישן לחדש |
| אוטונומי | תוכנית נפרדת לכל ברית ומסלול (`RedAutos`, `BlueAutos`), וכל הלוגיקה פעם אחת ב-`MainAuto`. **בלי שימוש בשלט אחרי INIT** | אסור לגעת בשלט אחרי INIT, לכן בוחרים ברשימה ב-Driver Station; אין כפילות של קוד; המסלולים נבנים כבר ב-INIT כדי לא לבזבז זמן אחרי ▶ |
| מערכת צירים לשתי הבריתות | אותן נקודות לאדום ולכחול; רק ה-CELL שהמצלמה מחפשת מתחלף (`MainAuto.forAlliance`) | המגרש סימטרי בסיבוב 180°; כך עבד גם הקוד הקודם. ב-TeleOp: "קדימה" של הנהג = 90° לשתי הבריתות |
| רצף ירי | Action אחד (`Robot.shootAction`) לאוטונומי ול-TeleOp | אותו קוד בשני המקומות; ב-TeleOp רץ דרך `ActionRunner` בלי לעצור את הנהיגה |
| שוטר | בקר PIDF בקוד שלנו + פיצוי מתח, המהירות נמדדת מהאנקודר של המנוע | אותו חישוב כמו בקוד הקודם של הקבוצה. המקדמים כוילו לשני מנועים, וצריך לבדוק אותם שוב |
| כיוון ל-HIVE | הצריח עוקב לבד אחרי ה-CELL הקרוב של הברית מרגע ▶, לפי האודומטריה ומציר הצריח (48 מ"מ מאחורי המרכז). סיבוב הרובוט מפוצה (`TURRET_F`). X מכבה ומדליק. מיקום לא ידוע = הצריח מחכה ב-0 (אחורה). תיקון מהמצלמה: שלב 4 | הנהג חופשי לנסוע, והצריח כבר מכוון כשמגיעים לירות. מחליף את `HiveLock`, שסובב את כל הרובוט |
| צריח – טווח | ±180°, כלומר כל כיוון. כשה-HIVE עובר את כיוון האיסוף הצריח עושה סיבוב כמעט שלם לצד השני (בסימולציה בערך 1.3 שניות) | החלטת הצוות אחרי שינוי מכני. הסיבוב חזרה מונע מהכבלים להסתבך |
| צריח – תקיעה | הצריח ממשיך לנסות גם כשהוא תקוע, בלי התרעת תקלה (`STALL_STOP_ENABLED = false`). **סיכון:** אם כבל האנקודר מתנתק, הצריח מסתובב בלי לעצור וגבולות התנועה לא מגנים. אז לוחצים Stop | החלטת הצוות |
| מהירות השוטר לפי מרחק | כשהצריח עוקב והשוטר פועל, המהירות נקבעת באינטרפולציה מטבלה (`SHOT_TABLE`). X לא מפעיל את השוטר. כשמכבים את המעקב נשארים במהירות האחרונה. באוטונומי: `prepareShot` מסובב את השוטר מראש למהירות של נקודת הירי הבאה, ו-`shoot` מתאים למרחק האמיתי ומחכה למהירות לפני הכדור הראשון (אחרי 4 שניות יורים בכל זאת) | טבלה ממדידות אמיתיות פשוטה ומדויקת יותר מנוסחה. הנהג מחליט מתי השוטר עובד |
| מערכת ירי חדשה עם צריח | מחליפה את השוטר הקודם: צריח (5203, 435RPM, תמסורת 24:96), הוד 43°–73° בסרבו, שוטר במנוע אחד, Limelight **על הצריח**. מכוונים ל-CELL הקרוב. יחידות באינצ'ים | לפי אפיון הצוות. מנוע אחד לשוטר כי R503 מגביל ל-8 מנועים, ועם הצריח מגיעים בדיוק ל-8 |
| צריח – זוויות ואיפוס | 0 = אחורה (הפוך מהאיסוף), חיובי = נגד כיוון השעון במבט מלמעלה. מציבים ביד ב-0 לפני ה-INIT הראשון אחרי הדלקה. האפס נשמר בין האוטונומי ל-TeleOp עד שהרובוט נכבה (`zeroIfNeeded`). תיקון: A ב-INIT של ה-TeleOp | האנקודר לא יודע איפה הצריח באמת, וב-INIT של ה-TeleOp אסור להזיז מנועים (G403) |
| צריח – סדר העבודה | PR לכל שלב, עם בדיקה על הרובוט ביניהם: 1. `Turret`  2. `Hood`  3. מעקב לפי אודומטריה וחיבור ל-`Robot`  4. תיקון מהמצלמה  5. טבלה חדשה (מהירות + זווית הוד)  6. תנאי מוכנות | קל למצוא תקלה כשבודקים דבר אחד בכל פעם |
| איפוס ב-TeleOp | OPTIONS קובע רק את "קדימה" של הנהג, מכל מקום. SHARE קובע מיקום, זווית ו"קדימה" יחד, ורק בפינה של ה-GARDEN שלנו: צמוד לשני הקירות, האיסוף פונה לצד של ה-LOADING ZONE של הברית השנייה (90°) | תיקון כיוון נהיגה צריך להיות אפשרי מכל מקום, בלי לקלקל את המיקום. הפינה היא מקום שקל לחזור אליו במדויק |
| ברית ב-TeleOp | מגיעה מהאוטונומי, בלי לגעת בשלט. רק לאימון בלי אוטונומי: אפשר לשנות ב-INIT של ה-TeleOp (X = כחול, B = אדום) | הנעילה חייבת לדעת איזה HIVE שלנו, גם באימון בלי אוטונומי |
| קבועים וכיול | תיקייה לכל מערכת, ובה מחלקת הלוגיקה ומחלקת ה-`Constants` | הפרדה בין "מה המערכת עושה" ל"באילו מספרים"; כל מי שמכוונן פותח קובץ קטן אחד |
| ההנעה כ-Subsystem | `Drivetrain` עוטף את `MecanumDrive` של Road Runner ולא משנה אותו; שאר הקוד מדבר רק עם `robot.drive` | אותו מבנה כמו שאר המערכות, בלי לגעת בספרייה חיצונית |
| זיהוי לחיצות | `gamepad.aWasPressed()` וכו' – מובנה ב-SDK | אין צורך במחלקה משלנו |
| הערות בקוד | עברית | התלמידים חדשים בתכנות |
| הקוד הקודם של הקבוצה | לוקחים ממנו **רק ערכים יבשים** (שמות config, PIDF, כיולים, מיקומי סרבו, כיוונים) – לא לוגיקה | הוא נכתב על ידי תלמידים בלי ניסיון; כל הלוגיקה נכתבת מחדש לפי הארכיטקטורה כאן |
| רצף ירי – איסוף | האיסוף רץ יחד עם ההובלה בזמן הירי, ובסוף חוזר למצב שהיה לפניו | עוזר לדחוף את הכדורים האחרונים לשוטר |
| איסוף והובלה | מנוע DC לכל אחד | החלטת חומרה |
| שוטר – חומרה | מנוע DC אחד (קודם היו שניים) | החלטת הצוות; גם מפנה מקום למנוע הצריח במגבלת 8 המנועים (R503) |
| סוג כדורים | רק POLLEN | הרובוט אוסף רק את הכדורים הקטנים, לכן G408 לא רלוונטי |

---

## 5. סיכום המשחק – BioBuzz

מקור: Competition Manual, גרסה TU14. בכל ספק – המדריך הרשמי קובע.

### תזמון המשחק

| שלב | משך | הערות |
|---|---|---|
| AUTO | 30 שניות | ללא נהגים |
| מעבר | 8 שניות | **אסורה כל תנועה ממונעת** (G403) |
| TELEOP | 2 דקות | בדקה האחרונה (1:00) – נפתח ניקוד ה-FLOWER |

### אלמנטים במגרש

- **POLLEN** – 40 כדורים צהובים, ~7.1 ס"מ. כל רובוט מתחיל עם 4 טעונים.
- **NECTAR** – 8 אדומים + 8 כחולים, ~9.1 ס"מ.
- **HIVE** – מבנה במרכז המגרש, אחד לכל ברית. לכל HIVE שני CELLS על ציר; תמיד אחד פונה למעלה. ירי מספיק כדורים ל-CELL העליון גורם ל-HIVE להתהפך (**TIP**).
- **FLOWER** – 4 על קיר המגרש. מכניסים כדורים מלמעלה; מהפתח התחתון מותר להוציא **רק POLLEN**.
- **GARDEN** – אזור לכל ברית בפינה.
- **LOADING ZONE** – אזור החנייה של כל ברית.

### ניקוד

| פעולה | AUTO | TELEOP |
|---|---|---|
| LEAVE (לזוז מהקיר) | 3 | – |
| PARK ב-LOADING ZONE | 5 | 5 |
| **HIVE TIP** | **20** | **20** |
| כדור שנשאר ב-CELL עליון בסוף | – | 2 |
| Bottom NECTAR Bonus ב-FLOWER | – | 5 |
| כדור ב-FLOWER שבבעלותנו | – | 2 |
| כדור ב-GARDEN | – | 1 |

**נקודות דירוג (RP):** 4 TIPS = RP אחד, 7 TIPS = RP נוסף, LEAVE+PARK ≥ 16 = RP. **הירי ל-HIVE הוא לב המשחק.**

### AprilTags

תגים ממשפחת **36h11**, באשכולות של 4 על **התחתית** של כל CELL, **פונים כלפי מטה** לרצפה:

| CELL | IDs |
|---|---|
| אדום – צד רחוק מהקהל | 30, 31, 32, 33 |
| אדום – צד הקהל | 34, 35, 36, 37 |
| כחול – צד הקהל | 38, 39, 40, 41 |
| כחול – צד רחוק מהקהל | 42, 43, 44, 45 |

לפי ה-IDs אפשר לדעת איזה CELL המצלמה רואה – ולכן איזה CELL פונה למעלה ולאן לכוון.

### חוקים שמשפיעים ישירות על הקוד

| חוק | מה אומר | מה זה אומר לקוד |
|---|---|---|
| **G403** | אסורה תנועה ממונעת במעבר AUTO→TELEOP | ב-`init` של TeleOp **לא שולחים פקודות לסרבואים או למנועים**. גם "רעידה" של סרבו היא עבירה (MAJOR FOUL = 20 נק' ליריב) |
| **G404** | הרובוט עוצר בסוף TELEOP | כל המנגנונים כבים כשה-OpMode נעצר |
| **G407** | מקסימום 4 אלמנטים ברובוט | ספירת כדורים ועצירה אוטומטית של האיסוף ב-4 |
| **G408** | אסור לשלוט ב-NECTAR של היריב | ייתכן שנדרש זיהוי צבע ודחייה |
| **G410** | NECTAR ל-FLOWER רק בדקה האחרונה | טיימר ב-TeleOp + רטט לנהג ב-1:00 וב-0:20 |
| **G417** | משפיעים על HIVE רק בירי ל-CELL העליון | הקוד צריך לדעת איזה CELL למעלה |
| **G418** | מ-FLOWER מוציאים רק POLLEN, ורק מלמטה | רלוונטי למנגנון ה-Flower |

---

## 6. הרובוט והמנגנונים

הרובוט **בנוי ומוכן**.

| מנגנון | תיאור | התנהגות |
|---|---|---|
| הנעה | Mecanum + goBILDA Pinpoint | ניווט עם Road Runner |
| איסוף (Intake) | מנוע DC, אוסף POLLEN מהרצפה | דולק / כבוי / אחורה |
| הובלה (Transfer) | מנוע DC, מעביר כדורים מהאיסוף לירי | דולק / כבוי / אחורה |
| ירי (Shooter) | flywheel עם מנוע DC אחד | בקרת מהירות (velocity); יורים רק כשהמהירות בטווח היעד. **hood מתכוונן מתוכנן להמשך** – הקוד ישאיר לו מקום |
| Flower (לא מותקן כרגע) | סרבו עם רמפה בקצה | הסרבו יורד מתחת לפתח התחתון של ה-FLOWER והכדורים מתגלגלים לתוך הרובוט |
| מעצור כדורים | סרבו | שני מצבים: **סגור** באיסוף (ברירת מחדל), **פתוח** בירי |
| Limelight 3A | מצלמה | **עכשיו:** באוטונומי – זיהוי לאן ה-HIVE נוטה ובחירת מסלול. **ב-TeleOp:** עוד לא בשימוש (שלב 4). מותקנת על הצריח |

---

## 7. ארכיטקטורה

### מבנה הקבצים

כל הקוד שלנו נמצא ב-`TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`:

```
teamcode/
├── roadrunner/             ← כל קובצי Road Runner (מה-quickstart). רק הצוות מעדכן, אחרי כיול
│   ├── MecanumDrive.java             הנעה ומסלולים, שמות וכיווני המנועים, PARAMS
│   ├── PinpointLocalizer.java        מיקום מה-Pinpoint
│   ├── Localizer.java, Drawing.java
│   ├── TankDrive.java, OTOSLocalizer.java, *DeadWheelLocalizer.java
│   │                                 לא בשימוש, נשארים כי tuning צריך אותם
│   ├── messages/
│   └── tuning/                       תוכניות הכיול
│
├── Robot.java              ← "הרובוט": מחזיק את כל תתי-המערכות + רצף הירי
├── RobotConstants.java     ← רק קבועים שלא שייכים למערכת אחת (רצף ירי)
│
├── subsystems/             ← תיקייה לכל מערכת, ובה שתי מחלקות: לוגיקה + Constants (כיול וקבועים)
│   ├── drivetrain/       ← הנעה: עוטף את MecanumDrive של Road Runner
│   │   ├── Drivetrain.java
│   │   └── DrivetrainConstants.java
│   ├── intake/           ← מנוע איסוף
│   │   ├── Intake.java
│   │   └── IntakeConstants.java
│   ├── transfer/         ← מנוע הובלה
│   │   ├── Transfer.java
│   │   └── TransferConstants.java
│   ├── shooter/          ← flywheel, מנוע אחד, בקרת מהירות
│   │   ├── Shooter.java
│   │   └── ShooterConstants.java
│   ├── flowercollector/  ← סרבו רמפה ל-FLOWER
│   │   ├── FlowerCollector.java
│   │   └── FlowerCollectorConstants.java
│   ├── ballstopper/      ← סרבו מעצור
│   │   ├── BallStopper.java
│   │   └── BallStopperConstants.java
│   ├── turret/           ← צריח: סיבוב השוטר והמצלמה
│   │   ├── Turret.java
│   │   └── TurretConstants.java
│   ├── hood/             ← הוד: זווית הירי (חדש, עוד לא מחובר ל-Robot)
│   │   ├── Hood.java
│   │   └── HoodConstants.java
│   └── vision/           ← Limelight + AprilTags של ה-HIVE
│       ├── Vision.java
│       └── VisionConstants.java
│
├── opmodes/
│   ├── teleop/MainTeleOp.java   TeleOp, Field-Centric, שני נהגים, כפתורים כמו בקוד הקודם
│   ├── teleop/ShooterTableTuner.java   תוכנית מדידה: מהירות שוטר לכל מרחק
│   ├── teleop/TurretTest.java   תוכנית בדיקה לצריח בלבד
│   ├── teleop/HoodTest.java     תוכנית מדידה למיקומי הסרבו של ההוד
│   └── auto/
│       ├── MainAuto.java        הבסיס: 4 המסלולים וכל הלוגיקה (לא מופיע ב-Driver Station)
│       ├── RedAutos.java        4 התוכניות של הברית האדומה
│       └── BlueAutos.java       4 התוכניות של הברית הכחולה
│
└── util/
    ├── Alliance.java         RED / BLUE
    ├── PoseStorage.java      מעביר מיקום וברית מהאוטונומי ל-TeleOp
    ├── HiveAim.java + HiveAimConstants.java   מחשב לאן הצריח צריך לפנות ואת המרחק ל-HIVE
    ├── InterpolationTable.java   טבלת אינטרפולציה: מחשב ערכים בין מדידות
    ├── MatchTimer.java       שעון TeleOp + רטט ב-1:00 וב-0:20
    ├── ActionRunner.java     מריץ Actions ב-TeleOp בלי לעצור את הנהיגה
    ├── WaitUntilAction.java  Action: מחכה לתנאי או ל-timeout
    └── IfAction.java         Action: "אם... אז... אחרת" בזמן ריצה
```

### כפתורי הנהגים (`MainTeleOp`)

| גיימפד | כפתור | פעולה |
|---|---|---|
| gamepad1 | סטיק שמאלי | נסיעה Field-Centric |
| gamepad1 | סטיק ימני (X) | סיבוב |
| gamepad1 | options | איפוס כיוון בלבד, מכל מקום ("קדימה" = לאן שהרובוט מסתכל עכשיו). לא משנה מיקום ולא משפיע על הצריח |
| gamepad1 | share | איפוס כללי (מיקום וכיוון): **רק** כשהרובוט צמוד לפינה של ה-GARDEN שלנו והאיסוף פונה לצד של ה-LOADING ZONE של הברית השנייה |
| gamepad1 | RB (החזקה) | איסוף: איסוף + הובלה פנימה |
| gamepad1 | LB (החזקה) | הוצאה: איסוף + הובלה החוצה |
| gamepad1 | RT | הפעלת השוטר (1680 ticks/s). כשהצריח עוקב המהירות משתנה לפי המרחק |
| gamepad1 | LT | עצירת השוטר |
| gamepad1 | X | כיבוי והדלקה של מעקב הצריח (כבוי = הצריח חוזר ל-0, אחורה). בתקלה: מנקה ומנסה שוב. ב-▶ המעקב דולק |
| gamepad1 | A (ב-INIT בלבד) | קביעת אפס לצריח, כשהוא פונה בדיוק אחורה (הפוך מהאיסוף) |
| gamepad2 | LB (החזקה) | מעצור פתוח; כשעוזבים – נסגר |
| gamepad2 | A | רמפת FLOWER למטה (כרגע כבוי) |
| gamepad2 | B | רמפת FLOWER למעלה (כרגע כבוי) |
| gamepad2 | D-pad שמאלה | שוטר אחורה ל-2 שניות |

**ירי ב-TeleOp:** gamepad1 RT (שוטר) → gamepad2 מחזיק LB (מעצור פתוח) → gamepad1 מחזיק RB (הכדורים נדחפים לשוטר).

### המסלולים האוטונומיים (`MainAuto`)

בוחרים ברשימת ה-Autonomous ב-Driver Station, **לפני** INIT. אחרי INIT לא נוגעים בשלט.

| מסלול | אדום | כחול |
|---|---|---|
| `TWO_TIP_AND_PARK` | Red - Two Tip | Blue - Two Tip |
| `ONE_TIP_AND_PARK` | Red - One Tip | Blue - One Tip |
| `WAIT_FOR_PARTNER` | Red - Wait For Partner | Blue - Wait For Partner |
| `FORWARD` | Red - Forward | Blue - Forward |

| מסלול | מקור בקוד הקודם | התחלה | תקציר |
|---|---|---|---|
| `TWO_TIP_AND_PARK` | `RedTwoTipAndPark` / `BlueTwoTipAndPark` | (62, -13, 0°) | ירי → GARDEN → בדיקת HIVE → A: ירי, FLOWER קרוב, ירי / B: צד שני, ירי, FLOWER רחוק, ירי → חנייה |
| `ONE_TIP_AND_PARK` | `RedOneTipAndPark` | (62, -13, 0°) | כמו TWO_TIP עם נקודות GARDEN אחרות; במסלול A אין ירי שני |
| `WAIT_FOR_PARTNER` | `teambetterthanus` / `teambetterthanusblue` | (-68, -16, 180°) | נקודת ירי → מחכים שהשותף יטה את ה-HIVE (עד 20 שניות) → ירי → חנייה |
| `FORWARD` | `forward` | (-68, -16, 180°) | נסיעה ישרה עד x = 6.7 |

### מחלקת כיול לכל מערכת

לכל מערכת יש שתי מחלקות, זו ליד זו:

- **`Intake.java`** – הלוגיקה: מה המערכת עושה.
- **`IntakeConstants.java`** – הנתונים: שמות ב-config, כיוונים, עוצמות, מיקומים, PIDF וזמנים.

כדי לכוונן פותחים רק את קובץ ה-`Constants`. ב-Dashboard כל מערכת מופיעה בנפרד, בשם המחלקה.

**מערכת חדשה** (לדוגמה `Lift`) מקבלת תיקייה משלה, ובה שתי המחלקות:

```
subsystems/lift/          ← שם התיקייה באותיות קטנות, בלי רווחים
├── Lift.java             ← הלוגיקה
└── LiftConstants.java    ← הקבועים
```

השורה הראשונה בשני הקבצים: `package org.firstinspires.ftc.teamcode.subsystems.lift;`
לא כותבים מספרים בתוך הלוגיקה.

| מערכת | מחלקת הכיול |
|---|---|
| איסוף | `IntakeConstants` |
| הובלה | `TransferConstants` |
| שוטר | `ShooterConstants` |
| רמפת FLOWER | `FlowerCollectorConstants` |
| מעצור | `BallStopperConstants` |
| מצלמה | `VisionConstants` |
| צריח | `TurretConstants` |
| הוד | `HoodConstants` |
| כיוון ל-HIVE, מיקומי ה-CELLS | `HiveAimConstants` (ב-`util/`) |
| הנעה – TeleOp | `DrivetrainConstants` ("קדימה" של הנהג, deadband, מידות הרובוט והאיפוס בפינה) |
| הנעה – שמות וכיווני מנועים, כיול Road Runner | `MecanumDrive.java`, `PinpointLocalizer.java` – רק הצוות מעדכן. אין להם עותק ב-`DrivetrainConstants`, כי גם תוכניות הכיול קוראות משם |

### התבנית של כל Subsystem

כל מנגנון בנוי מארבעה חלקים, באותו סדר:

1. **משתנים** – הרכיבים (`private final DcMotorEx motor`) והמצב הנוכחי.
2. **בנאי** – מוצא את הרכיבים ב-`hardwareMap` ומגדיר כיוון. **לא מזיז כלום** (חוק G403).
3. **פקודות** – פונקציות פשוטות: `on()`, `off()`, `open()`, `spinUp()`.
4. **Actions** – אותן פקודות כ-Actions של Road Runner: `onAction()`, `openAction()`.

### מחזור החיים של OpMode

| שלב | מה קורה | מותר להזיז? |
|---|---|---|
| INIT | `new Robot(...)`, בחירות, קריאה מהמצלמה | **לא** (G403) |
| START | `robot.start()` – סוגר מעצור, מרים רמפה | כן |
| LOOP | `robot.update()`, נהיגה, מנגנונים, `actions.update()` | כן, **בלי `sleep()`** |
| STOP | `robot.stopAll()` | – |

### רצף הירי (`Robot.shootAction`)

```
סיבוב שוטר → המתנה למהירות (עד timeout) → פתיחת מעצור → הובלה + איסוף דוחפים → עצירת הובלה, החזרת האיסוף למצב הקודם → סגירת מעצור
```

### איך עובדים עם הקוד

- כל מקום שצריך לשנות מסומן ב-`TODO`. ב-Android Studio: **View → Tool Windows → TODO** מציג את כולם.
- מספרים (עוצמות, מיקומי סרבו, RPM, PIDF) – במחלקת ה-`Constants` של כל מערכת. אפשר לכוונן ב-FTC Dashboard
  (`http://192.168.43.1:8080/dash` כשמחוברים ל-Wi-Fi של הרובוט) ואז להעתיק את הערך הטוב לקוד.
- שמות ההנעה וה-Pinpoint – ב-`MecanumDrive.java` (`leftFront` וכו') וב-`PinpointLocalizer.java` (`pinpoint`).

---

## 8. מפת חומרה

השמות בטבלה חייבים להיות **זהים** לשמות ב-Robot Configuration על ה-Control Hub.
השמות כאן הם ברירות המחדל בקוד. אם ב-config יש שם אחר – משנים בקוד (בקובץ שבעמודה האחרונה) ומעדכנים כאן.

| מנגנון | רכיב | סוג ב-config | שם ב-config | איפה בקוד |
|---|---|---|---|---|
| הנעה | מנוע קדמי שמאלי | DC Motor | `fl` | `MecanumDrive.java` |
| הנעה | מנוע אחורי שמאלי | DC Motor | `bl` | `MecanumDrive.java` |
| הנעה | מנוע אחורי ימני | DC Motor | `br` | `MecanumDrive.java` |
| הנעה | מנוע קדמי ימני | DC Motor | `fr` | `MecanumDrive.java` |
| הנעה | Pinpoint | goBILDA Pinpoint | `pinpoint` | `PinpointLocalizer.java` |
| איסוף | מנוע | DC Motor | `intake` | `IntakeConstants.java` |
| הובלה | מנוע | DC Motor | `transfer` | `TransferConstants.java` |
| ירי | מנוע השוטר (**עם אנקודר**) | DC Motor | `ShooterL` ⏳ לוודא | `ShooterConstants.java` |
| Flower | סרבו | Servo | `servoflower` (לא נדרש כל עוד `FLOWER_INSTALLED = false`) | `FlowerCollectorConstants.java` |
| מעצור | סרבו | Servo | `stopper` | `BallStopperConstants.java` |
| מצלמה | Limelight 3A | Limelight3A | `limelight` | `VisionConstants.java` |
| צריח | goBILDA 5203, 435RPM (עם אנקודר) | DC Motor | `turret` ⏳ לוודא | `TurretConstants.java` |
| הוד | סרבו SWYFT | Servo | `Hood` | `HoodConstants.java` |

מקור השמות: הקוד הקודם של הקבוצה. מנגנון חדש שעוד לא מחובר – רושמים את השם שלו בהערה במחלקת ה-`Constants` שלו עד שיחובר.

### ערכים שהועתקו מהקוד הקודם של הקבוצה

| מה | ערך | איפה בקוד |
|---|---|---|
| Road Runner – מודל הנעה | `inPerTick = 0.001933`, `trackWidthTicks = 5843.15` | `MecanumDrive.java` |
| Road Runner – feedforward | `kS = 1.68`, `kV = 0.0002`, `kA = 0.000038` | `MecanumDrive.java` |
| Road Runner – בקר מסלול | `axialGain = 10`, `lateralGain = 8`, `headingGain = 14` | `MecanumDrive.java` |
| כיווני הנעה | `fl` REVERSE, `bl` REVERSE, `fr` FORWARD, `br` FORWARD (שונה ב-2026-12-29, אחרי מעבר למנועים בלי גירים של 90°) | `MecanumDrive.java` |
| Pinpoint | encoder מקביל REVERSED (שונה ב-2026-12-29), ניצב REVERSED | `PinpointLocalizer.java` |
| Limelight | pipeline 0, הטיה 30°, גובה עדשה 0.31 מ', המצלמה פונה **לאחור** (yaw 180°) | `VisionConstants.java` |
| שוטר | יעד 1680 ticks/s, P=0.065, F=0.000757, מתח אידיאלי 11.5V | `ShooterConstants.java` |
| מעצור | סגור 0.55, פתוח 0.4 | `BallStopperConstants.java` |
| Flower | למעלה 0.8, למטה 0.34 | `FlowerCollectorConstants.java` |
| איסוף / הובלה | איסוף 1.0 / -0.6 (כיוון FORWARD), הובלה 1.0 / -1.0 (כיוון REVERSE). הכיוונים הוחלפו ב-2026-12-29 | `IntakeConstants.java`, `TransferConstants.java` |

---|---|---|---|---|---|
| הנעה | מנוע קדמי שמאלי | DC Motor | `leftFront` | ⏳ | `MecanumDrive.java` |
| הנעה | מנוע אחורי שמאלי | DC Motor | `leftBack` | ⏳ | `MecanumDrive.java` |
| הנעה | מנוע אחורי ימני | DC Motor | `rightBack` | ⏳ | `MecanumDrive.java` |
| הנעה | מנוע קדמי ימני | DC Motor | `rightFront` | ⏳ | `MecanumDrive.java` |
| הנעה | Pinpoint | goBILDA Pinpoint | `pinpoint` | I2C ⏳ | `PinpointLocalizer.java` |
| איסוף | מנוע | DC Motor | `intake` | ⏳ | `IntakeConstants.java` |
| הובלה | מנוע | DC Motor | `transfer` | ⏳ | `TransferConstants.java` |
| ירי | מנוע השוטר | DC Motor | `ShooterL` | ⏳ | `ShooterConstants.java` |
| Flower | סרבו | Servo | `flower` | ⏳ | `FlowerCollectorConstants.java` |
| מעצור | סרבו | Servo | `stopper` | ⏳ | `BallStopperConstants.java` |
| מצלמה | Limelight 3A | Limelight3A | `limelight` | USB | `VisionConstants.java` |

**יציאות המנועים** (לפי הצוות, 2026-12-28):

| פורט | Expansion Hub | Control Hub |
|---|---|---|
| 0 | `intake` | `transfer` |
| 1 | `fl` | `ShooterL` (עם אנקודר) |
| 2 | `fr` | `turret` (עם אנקודר) |
| 3 | `bl` | `br` |

---

## 9. התקנה, בנייה וצריבה לרובוט

### התקנה (פעם אחת לכל מחשב)

1. להתקין [Android Studio](https://developer.android.com/studio) (הגרסה העדכנית).
2. לשכפל את המאגר: ב-Android Studio – **File → New → Project from Version Control**, להדביק
   `https://github.com/MishMash-12016/Biobuzz-2027-main` וללחוץ **Clone**.
3. לחכות שה-Gradle Sync יסתיים (בפעם הראשונה זה לוקח כמה דקות – מוריד את ה-SDK ואת Road Runner).

### בנייה וצריבה

1. להתחבר ל-Wi-Fi של ה-Control Hub (או בכבל USB).
2. לוודא שה-Hub מופיע ברשימת המכשירים למעלה ב-Android Studio.
3. ללחוץ על ▶ **Run 'TeamCode'**.
4. ב-Driver Station: אוטונומי – לבחור תוכנית מהקבוצה **Red** או **Blue**; TeleOp – `Main TeleOp` מהקבוצה **MishMash**.

### לפני הנסיעה הראשונה – כיול Road Runner

לפי [המדריך הרשמי של Road Runner](https://rr.brott.dev/docs/v1-0/tuning/), עם ה-OpModes שבתיקייה `roadrunner/tuning`.
הערכים נכנסים ל-`MecanumDrive.java` (`PARAMS`) ול-`PinpointLocalizer.java` (`PARAMS`).

---

## 10. תהליך עבודה בגיט

**כלל:** אף שינוי לא נכנס ישירות ל-`main`. `main` הוא תמיד הקוד התקין שצורבים לרובוט.

### מושגים

- **ענף (branch)** – עותק נפרד של הקוד שבו עובדים על שינוי אחד, בלי לגעת ב-`main`.
- **Pull Request (PR)** – דף בגיטהאב שמציג בדיוק אילו שורות השתנו (ירוק = נוסף, אדום = נמחק), עם הסבר. שם בודקים, מעירים ומאשרים.
- **Merge** – מיזוג השינוי המאושר לתוך `main`.

### שלבי העבודה

1. Claude פותח ענף חדש מ-`main` העדכני.
2. Claude כותב את השינוי, מעדכן את ה-README, ועושה קומיט.
3. Claude דוחף את הענף ופותח PR עם הסבר מלא: איפה, מה ולמה.
4. המנטור או תלמיד עוברים על ה-PR ומשאירים הערות לפי הצורך; Claude מתקן באותו ענף.
5. אחרי אישור – לוחצים **Merge** בגיטהאב.

### שמות ענפים

| סוג | תבנית | דוגמה |
|---|---|---|
| פיצ'ר חדש | `feature/<שם>` | `feature/shooter` |
| תיקון באג | `fix/<שם>` | `fix/intake-jam` |
| תיעוד | `docs/<שם>` | `docs/game-summary` |

### הודעות קומיט

בפורמט Conventional Commits, למשל: `feat: add shooter velocity control`, `fix: stop intake at 4 balls`, `docs: update README`.

---

## 11. יומן שינויים

| תאריך | שינוי | קבצים |
|---|---|---|
| 2026-12-20 | פתיחת המאגר: README ראשוני וקובץ כללים ל-Claude | `README.md`, `CLAUDE.md` |
| 2026-12-20 | תיעוד החלטות (Java, Android Studio, Mecanum, Pinpoint, Road Runner, ענף + PR), סיכום חוקי BioBuzz ותיאור המנגנונים | `README.md`, `CLAUDE.md` |
| 2026-12-21 | שלד הפרויקט: FTC SDK 12.0, Road Runner עם Pinpoint, כל ה-Subsystems, TeleOp Field-Centric ואוטונומי לדוגמה | `TeamCode/**`, `README.md` |
| 2026-12-21 | העתקת שמות config, כיולי Road Runner / Pinpoint / Limelight וערכי המנגנונים מהקוד הקודם של הקבוצה; השוטר עבר לבקר PIDF בקוד עם אנקודר אחד | `MecanumDrive.java`, `PinpointLocalizer.java`, `RobotConstants.java`, `Shooter.java`, `Robot.java`, `MainAuto.java`, `README.md` |
| 2026-12-21 | האיסוף רץ בזמן הירי; כלל חדש: מהקוד הקודם לוקחים רק ערכים, לא לוגיקה | `Robot.java`, `MainTeleOp.java`, `Shooter.java`, `README.md`, `CLAUDE.md` |
| 2026-12-21 | העברת 4 המסלולים האוטונומיים וכפתורי הנהגים מהקוד הקודם (רק נקודות, זמנים ומיפוי – לוגיקה חדשה) | `MainAuto.java`, `MainTeleOp.java`, `Robot.java`, `RobotConstants.java`, `subsystems/*`, `util/IfAction.java`, `util/WaitUntilAction.java`, `README.md` |
| 2026-12-21 | נעילה על ה-HIVE ב-TeleOp (gamepad1 X) ובחירת ברית ב-INIT של ה-TeleOp | `HiveLock.java`, `Vision.java`, `MainTeleOp.java`, `Robot.java`, `RobotConstants.java`, `README.md` |
| 2026-12-21 | האוטונומיים הופרדו לתוכניות לפי ברית ומסלול, בלי שימוש בשלט אחרי INIT; הברית נשמרת ל-TeleOp מיד אחרי ▶ | `MainAuto.java`, `RedAutos.java`, `BlueAutos.java`, `README.md` |
| 2026-12-22 | נעילה על ה-HIVE: ביטול בכל תזוזה של הסטיק הימני, התעלמות מלחיצה שנשארה מה-INIT, ו-telemetry לבדיקה (גרסת קוד, לחיצות, ביטולים) | `MainTeleOp.java`, `README.md` |
| 2026-12-22 | כלל חדש: Claude לא משנה ספריות חיצוניות (Road Runner, FTC SDK, Gradle), רק את המחלקות שלנו | `README.md`, `CLAUDE.md` |
| 2026-12-22 | מחלקת כיול (`Constants`) לכל מערכת; `RobotConstants` נשאר רק לקבועים משותפים. הערכים לא השתנו | `subsystems/*Constants.java`, `HiveLockConstants.java`, `RobotConstants.java`, כל המחלקות שמשתמשות בקבועים, `README.md`, `CLAUDE.md` |
| 2026-12-22 | ההנעה הפכה ל-Subsystem (`Drivetrain`); הנסיעה Field-Centric עברה אליו מה-TeleOp; `stopAll` עוצר גם את הגלגלים | `Drivetrain.java`, `DrivetrainConstants.java`, `Robot.java`, `RobotConstants.java`, `MainTeleOp.java`, `MainAuto.java`, `README.md` |
| 2026-12-22 | נעילה על ה-HIVE: `AIM_TOLERANCE_DEGREES` 1.5→2.0 ו-`AIM_MAX_POWER` 0.6→0.8 מהקוד הקודם, להקטנת הרעידה. `TURN_KD` ו-`MIN_TURN_POWER` לא הועתקו כי הם מגבירים רעידה | `HiveLockConstants.java`, `MainTeleOp.java`, `README.md` |
| 2026-12-22 | נעילה לפי אודומטריה ל-CELL הקרוב, עם תיקון של המצלמה; איפוס מיקום בפינה של ה-GARDEN (OPTIONS); הרובוט נח כשהוא מכוון, להקטנת הרעידה | `HiveLock.java`, `HiveLockConstants.java`, `Drivetrain.java`, `DrivetrainConstants.java`, `VisionConstants.java`, `PoseStorage.java`, `MainTeleOp.java`, `MainAuto.java`, `README.md` |
| 2026-12-22 | OPTIONS חזר לאפס רק את הכיוון; האיפוס הכללי בפינה עבר ל-SHARE | `MainTeleOp.java`, `Drivetrain.java`, `DrivetrainConstants.java`, `README.md` |
| 2026-12-23 | תיקייה לכל מערכת ב-`subsystems/`, ובה הלוגיקה והקבועים. הלוגיקה והערכים לא השתנו | `subsystems/*/`, `Robot.java`, `HiveLock.java`, `MainTeleOp.java`, `MainAuto.java`, `README.md`, `CLAUDE.md` |
| 2026-12-23 | לבקשת הצוות: כל קובצי Road Runner עברו לתיקייה `roadrunner/`. בקבצים האלה השתנו רק שורות `package` ו-`import`, והכיול זהה | `roadrunner/*`, `Drivetrain.java`, `MainTeleOp.java`, `README.md`, `CLAUDE.md` |
| 2026-12-23 | מהירות השוטר לפי המרחק מה-HIVE (אינטרפולציה) בזמן נעילה, ותוכנית מדידה `Shooter Table Tuner` | `InterpolationTable.java`, `ShooterTableTuner.java`, `Shooter.java`, `ShooterConstants.java`, `HiveLock.java`, `MainTeleOp.java`, `README.md` |
| 2026-12-23 | מילוי `SHOT_TABLE` במדידות מהרובוט | `ShooterConstants.java`, `MainTeleOp.java`, `README.md` |
| 2026-12-23 | אוטונומי: מהירות השוטר לפי המרחק מה-HIVE בכל ירי, במקום מהירות קבועה למסלול (`AUTO_*_SHOOTER_VELOCITY` הוסרו: 1650 / 1680 / 1650) | `MainAuto.java`, `HiveLock.java`, `Shooter.java`, `RobotConstants.java`, `README.md` |
| 2026-12-27 | מערכת ירי חדשה, שלב 1: Subsystem לצריח ותוכנית הבדיקה `Turret Test`. עוד לא מחובר ל-`Robot` | `Turret.java`, `TurretConstants.java`, `TurretTest.java`, `README.md` |
| 2026-12-27 | השוטר עבר למנוע אחד (`ShooterR` הוסר) | `Shooter.java`, `ShooterConstants.java`, `MainTeleOp.java`, `README.md` |
| 2026-12-27 | מערכת ירי חדשה, שלב 2: `Hood` ותוכנית המדידה `Hood Test`. עוד לא מחובר ל-`Robot` | `Hood.java`, `HoodConstants.java`, `HoodTest.java`, `README.md` |
| 2026-12-27 | מערכת ירי חדשה, שלב 3: הצריח מחובר ל-`Robot` ועוקב לבד אחרי ה-CELL הקרוב ב-TeleOp. `HiveLock` הוחלף ב-`HiveAim`. כיוון המנוע והגבולות לפי המדידה | `Turret.java`, `TurretConstants.java`, `HiveAim.java`, `HiveAimConstants.java`, `Robot.java`, `MainTeleOp.java`, `ShooterTableTuner.java`, `MainAuto.java`, `README.md` |
| 2026-12-29 | ה-0 של הצריח הפוך מהאיסוף, טווח ±180°, והיפוך הכיוון של האיסוף וההובלה, אחרי שינויים מכניים | `TurretConstants.java`, `Turret.java`, `HiveAim.java`, `IntakeConstants.java`, `TransferConstants.java`, `MainTeleOp.java`, `TurretTest.java`, `Robot.java`, `README.md` |
| 2026-12-29 | מנגנון ה-FLOWER כובה זמנית (`FLOWER_INSTALLED = false`), כי הוא לא מותקן | `FlowerCollector.java`, `FlowerCollectorConstants.java`, `MainTeleOp.java`, `README.md` |
| 2026-12-29 | כיווני מנועי ההנעה: `fl` ל-REVERSE ו-`fr` ל-FORWARD, אחרי שינוי מכני. לבקשה מפורשת של הצוות, שינוי חד-פעמי ב-`roadrunner/` | `MecanumDrive.java`, `MainTeleOp.java`, `README.md` |
| 2026-12-29 | כיוון מנוע הצריח: REVERSE ל-FORWARD. אחרי SHARE בפינה היעד היה נכון (138°-) אבל הצריח פנה ימינה במקום שמאלה | `TurretConstants.java`, `MainTeleOp.java`, `README.md` |
| 2026-12-29 | עצירת הצריח בתקיעה והתרעת התקלה בוטלו (`STALL_STOP_ENABLED = false`) | `Turret.java`, `TurretConstants.java`, `MainTeleOp.java`, `README.md` |
| 2026-12-29 | Pinpoint: כיוון הפוד המקביל ל-REVERSED, כי בנסיעה קדימה `y` ירד (63- ל-102.6-) והצריח התרחק מה-HIVE. באישור מפורש של הצוות, שינוי חד-פעמי ב-`roadrunner/` | `PinpointLocalizer.java`, `MainTeleOp.java`, `README.md` |
| 2026-12-29 | צריח מהיר ומדויק יותר: `TURRET_P` 0.015 ל-0.025, `TURRET_D` 0.001 ל-0.0015, `TURRET_S` 0.04 ל-0.10, `TURRET_MAX_POWER` 0.3 ל-0.6. הערכים מסימולציה | `TurretConstants.java`, `MainTeleOp.java`, `README.md` |
| 2026-12-30 | מעבר למאגר של הקבוצה `MishMash-12016/Biobuzz-2027-main`, עם כל ההיסטוריה. כללי העבודה שסוכמו בשיחה נכתבו ב-`CLAUDE.md` ובסעיף 2. תועדה תקלת הנורה הכתומה של ה-Pinpoint | `README.md`, `CLAUDE.md` |

---

## 12. מעבר בין חשבונות Claude

כדי להמשיך את העבודה מחשבון Claude אחר (למשל, החשבון של הקבוצה):

1. **גישה לגיטהאב.** בחשבון החדש מחברים את GitHub ל-Claude ומוודאים שיש גישה **כתיבה** למאגר `MishMash-12016/Biobuzz-2027-main`: המשתמש צריך הרשאת Write במאגר, ו-Claude GitHub App צריך להיות מותקן בארגון `MishMash-12016`.
2. **פתיחת שיחה על המאגר.** פותחים שיחה חדשה ב-Claude Code ובוחרים את המאגר הזה.
3. **הכללים נטענים אוטומטית.** Claude קורא את [`CLAUDE.md`](CLAUDE.md) ומקבל ממנו את כללי העבודה ואת ההפניה למסמך הזה.
4. **גישה לחוקי המשחק (אופציונלי).** כדי ש-Claude יוכל לקרוא את המדריך הרשמי, סביבת הענן צריכה לאפשר גישה ל-`ftc-resources.firstinspires.org`. הסיכום בסעיף 5 מספיק לרוב העבודה.
5. **הודעת פתיחה מומלצת:**
   > "קרא את README.md ותגיד לי מה המצב הנוכחי של הפרויקט ומה הצעד הבא."
6. **בדיקה.** מוודאים ש-Claude מסכם נכון את סעיף 3 (מצב נוכחי) ואת השאלות הפתוחות, ורק אז ממשיכים.

> **חשוב:** היסטוריית השיחות **לא** עוברת בין חשבונות. רק מה שכתוב במאגר עובר.
> לכן כל החלטה שהתקבלה בשיחה חייבת להיכתב כאן.
