package org.firstinspires.ftc.teamcode.util;

import java.util.Arrays;

/**
 * טבלת אינטרפולציה: יודעים את התשובה בכמה נקודות שמדדנו, ומחשבים את מה שביניהן.
 *
 * דוגמה: מדדנו שב-40 אינץ' צריך מהירות 1600, וב-60 אינץ' צריך 1700.
 *   50 אינץ' נמצא בדיוק באמצע, ולכן התשובה היא 1650.
 *
 * מחוץ לטבלה (קרוב מהנקודה הראשונה או רחוק מהאחרונה) מחזירים את הערך של הנקודה בקצה,
 * ולא מנחשים מהירות שאף פעם לא נבדקה.
 */
public class InterpolationTable {

    private final double[][] points; // כל שורה: {x, y}, מסודרות מה-x הקטן לגדול

    /** @param points שורות של {x, y}. לפחות אחת. הסדר לא משנה, המחלקה מסדרת לבד. */
    public InterpolationTable(double[][] points) {
        if (points.length == 0) {
            throw new IllegalArgumentException("InterpolationTable: הטבלה ריקה");
        }
        this.points = points.clone();
        Arrays.sort(this.points, (a, b) -> Double.compare(a[0], b[0]));
    }

    /** מחזיר את ה-y שמתאים ל-x. */
    public double get(double x) {
        double[] first = points[0];
        double[] last = points[points.length - 1];
        if (x <= first[0]) {
            return first[1];
        }
        if (x >= last[0]) {
            return last[1];
        }

        // מחפשים את הנקודה הראשונה שנמצאת אחרי x. x נמצא בינה לבין הנקודה שלפניה.
        int i = 1;
        while (points[i][0] < x) {
            i++;
        }
        double[] before = points[i - 1];
        double[] after = points[i];

        // איזה חלק מהדרך עברנו: 0 = בנקודה שלפני, 1 = בנקודה שאחרי, 0.5 = באמצע
        double part = (x - before[0]) / (after[0] - before[0]);
        return before[1] + part * (after[1] - before[1]);
    }
}
