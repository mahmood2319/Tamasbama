package ir.tamasbama.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final int INK = Color.rgb(30, 48, 58);
    private static final int TEAL = Color.rgb(8, 127, 140);
    private static final int BG = Color.rgb(245, 248, 250);
    private DB db;
    private LinearLayout list;
    private TextView stats;
    private EditText search;
    private String filter = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        db = new DB(this);
        getWindow().setStatusBarColor(Color.rgb(7,91,102));
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        buildScreen();
        refresh();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(24));
        root.setBackgroundColor(BG);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = text("تماس با ما", 27, Color.WHITE, true);
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(20),dp(20),dp(20),dp(20));
        hero.setBackground(round(TEAL,18));
        hero.addView(title);
        TextView subtitle = text("ثبت تماس‌ها و پیگیری ارتباط با مشتریان",14,Color.WHITE,false);
        subtitle.setPadding(0,dp(7),0,0);
        hero.addView(subtitle);
        root.addView(hero, params(-1,-2));

        stats = text("در حال آماده‌سازی…",15,INK,true);
        stats.setPadding(dp(4),dp(18),dp(4),dp(12));
        root.addView(stats);

        Button add = button("＋ ثبت تماس جدید");
        root.addView(add, params(-1,-2));
        add.setOnClickListener(v -> showEditor(null));

        Button report = button("گزارش و اشتراک‌گذاری");
        root.addView(report, spaced(-1,-2,8));
        report.setOnClickListener(v -> shareReport());

        TextView heading = text("فهرست تماس‌ها",19,INK,true);
        heading.setPadding(dp(3),dp(20),dp(3),dp(9));
        root.addView(heading);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setHint("جست‌وجو در نام، شماره یا موضوع تماس");
        search.setBackground(round(Color.WHITE,12));
        search.setPadding(dp(14),dp(10),dp(14),dp(10));
        root.addView(search, spaced(-1,-2,8));
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) { filter=s.toString(); refreshList(); }
            public void afterTextChanged(Editable e) {}
        });

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);
        TextView note = text("اطلاعات تماس‌ها فقط روی همین گوشی ذخیره می‌شود. این برنامه مکالمات را ضبط نمی‌کند.",12,Color.GRAY,false);
        note.setPadding(dp(4),dp(20),dp(4),0);
        root.addView(note);
    }

    private void refresh() {
        Cursor c=db.getReadableDatabase().rawQuery("SELECT COUNT(*), SUM(CASE WHEN date(created_at,'localtime')=date('now','localtime') THEN 1 ELSE 0 END), SUM(CASE WHEN follow_date IS NOT NULL AND follow_date<>'' AND follow_date<=date('now','localtime') AND status='در انتظار پیگیری' THEN 1 ELSE 0 END) FROM calls",null);
        int total=0,today=0,due=0;
        if(c.moveToFirst()){ total=c.getInt(0); today=c.getInt(1); due=c.getInt(2); } c.close();
        stats.setText("کل تماس‌ها: "+fa(total)+"     امروز: "+fa(today)+"     پیگیری‌های سررسیدشده: "+fa(due));
        refreshList();
    }

    private void refreshList() {
        if(list==null)return;
        list.removeAllViews();
        Cursor c=db.getReadableDatabase().rawQuery(
            "SELECT id,name,phone,company,topic,details,status,follow_date,created_at FROM calls WHERE name LIKE ? OR phone LIKE ? OR topic LIKE ? ORDER BY id DESC",
            new String[]{"%"+filter+"%","%"+filter+"%","%"+filter+"%"});
        if(c.getCount()==0){
            TextView empty=text("هنوز تماسی ثبت نشده است. برای شروع، «ثبت تماس جدید» را بزنید.",14,Color.GRAY,false);
            empty.setPadding(dp(12),dp(18),dp(12),dp(18));
            list.addView(empty); c.close(); return;
        }
        while(c.moveToNext()){
            final long id=c.getLong(0);
            String name=c.getString(1), phone=c.getString(2), company=c.getString(3), topic=c.getString(4), details=c.getString(5), status=c.getString(6), follow=c.getString(7), created=c.getString(8);
            LinearLayout card=new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(15),dp(13),dp(15),dp(13));
            card.setBackground(round(Color.WHITE,14));
            TextView n=text(name+"  ·  "+phone,16,INK,true); card.addView(n);
            if(company!=null&&!company.isEmpty()) card.addView(text(company,13,Color.GRAY,false));
            card.addView(text("موضوع: "+(topic==null?"—":topic),14,INK,false));
            card.addView(text("وضعیت: "+status+(follow==null||follow.isEmpty()?"":"  |  پیگیری: "+follow),13,TEAL,true));
            if(details!=null&&!details.isEmpty()) card.addView(text(details,13,Color.DKGRAY,false));
            TextView actions=text("باز کردن و ویرایش     ·     حذف",13,TEAL,true);
            actions.setPadding(0,dp(10),0,0); card.addView(actions);
            card.setOnClickListener(v -> showEditor(new Call(id,name,phone,company,topic,details,status,follow)));
            actions.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage("این تماس حذف شود؟").setNegativeButton("انصراف",null).setPositiveButton("حذف", (d,w)->{db.getWritableDatabase().delete("calls","id=?",new String[]{String.valueOf(id)});refresh();}).show());
            list.addView(card, spaced(-1,-2,9));
        }
        c.close();
    }

    private void showEditor(Call old) {
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(8),dp(4),dp(8),dp(4));
        EditText name=field("نام تماس‌گیرنده",old==null?"":old.name);
        EditText phone=field("شماره تلفن",old==null?"":old.phone);
        EditText company=field("شرکت یا مجموعه (اختیاری)",old==null?"":old.company);
        EditText topic=field("موضوع تماس",old==null?"":old.topic);
        EditText details=field("شرح گفتگو و نتیجه",old==null?"":old.details); details.setMinLines(3); details.setGravity(Gravity.TOP);
        Spinner status=new Spinner(this);
        String[] statuses={"پاسخ داده شد","در انتظار پیگیری","پیگیری انجام شد","تماس ازدست‌رفته"};
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,statuses);
        status.setAdapter(adapter);
        if(old!=null){int ix=Arrays.asList(statuses).indexOf(old.status);if(ix>=0)status.setSelection(ix);}
        EditText follow=field("تاریخ پیگیری (میلادی، مانند 2026-12-25)",old==null?"":old.follow);
        box.addView(name);box.addView(phone);box.addView(company);box.addView(topic);box.addView(details);
        TextView sl=text("وضعیت تماس",13,INK,true);box.addView(sl);box.addView(status);box.addView(follow);
        ScrollView wrap=new ScrollView(this);wrap.addView(box);
        new AlertDialog.Builder(this).setTitle(old==null?"ثبت تماس جدید":"ویرایش تماس").setView(wrap)
            .setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{
                if(name.getText().toString().trim().isEmpty()||phone.getText().toString().trim().isEmpty()){
                    Toast.makeText(this,"نام و شماره تماس را وارد کنید.",Toast.LENGTH_LONG).show();return;
                }
                ContentValues cv=new ContentValues();
                cv.put("name",name.getText().toString().trim());cv.put("phone",phone.getText().toString().trim());
                cv.put("company",company.getText().toString().trim());cv.put("topic",topic.getText().toString().trim());
                cv.put("details",details.getText().toString().trim());cv.put("status",status.getSelectedItem().toString());
                cv.put("follow_date",follow.getText().toString().trim());
                if(old==null){cv.put("created_at",new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(new Date()));db.getWritableDatabase().insert("calls",null,cv);}
                else db.getWritableDatabase().update("calls",cv,"id=?",new String[]{String.valueOf(old.id)});
                refresh(); Toast.makeText(this,"اطلاعات ذخیره شد.",Toast.LENGTH_SHORT).show();
            }).show();
    }

    private void shareReport() {
        StringBuilder out=new StringBuilder("گزارش تماس‌ها - تماس با ما\n");
        Cursor c=db.getReadableDatabase().rawQuery("SELECT name,phone,topic,status,follow_date,created_at FROM calls ORDER BY id DESC",null);
        int count=c.getCount(); out.append("تعداد کل: ").append(fa(count)).append("\n\n");
        while(c.moveToNext()){
            out.append("نام: ").append(c.getString(0)).append("\nشماره: ").append(c.getString(1))
              .append("\nموضوع: ").append(c.getString(2)).append("\nوضعیت: ").append(c.getString(3));
            if(c.getString(4)!=null&&!c.getString(4).isEmpty())out.append("\nپیگیری: ").append(c.getString(4));
            out.append("\n--------------------\n");
        } c.close();
        Intent send=new Intent(Intent.ACTION_SEND);send.setType("text/plain");send.putExtra(Intent.EXTRA_TEXT,out.toString());
        startActivity(Intent.createChooser(send,"اشتراک‌گذاری گزارش"));
    }

    private EditText field(String hint,String value){EditText e=new EditText(this);e.setSingleLine(false);e.setTextSize(14);e.setHint(hint);e.setText(value);e.setPadding(dp(10),dp(7),dp(10),dp(7));return e;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setTextSize(15);b.setBackground(round(TEAL,13));return b;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.RIGHT);t.setTextDirection(View.TEXT_DIRECTION_RTL);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private android.graphics.drawable.GradientDrawable round(int color,int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private LinearLayout.LayoutParams params(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    private LinearLayout.LayoutParams spaced(int w,int h,int bottom){LinearLayout.LayoutParams p=params(w,h);p.bottomMargin=dp(bottom);return p;}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private String fa(int n){return String.valueOf(n).replace("0","۰").replace("1","۱").replace("2","۲").replace("3","۳").replace("4","۴").replace("5","۵").replace("6","۶").replace("7","۷").replace("8","۸").replace("9","۹");}

    static class Call {
        long id;String name,phone,company,topic,details,status,follow;
        Call(long i,String n,String p,String c,String t,String d,String s,String f){id=i;name=n;phone=p;company=c;topic=t;details=d;status=s;follow=f;}
    }
    static class DB extends SQLiteOpenHelper {
        DB(Context c){super(c,"tamasbama.db",null,1);}
        public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE calls(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,phone TEXT NOT NULL,company TEXT,topic TEXT,details TEXT,status TEXT,follow_date TEXT,created_at TEXT)");}
        public void onUpgrade(SQLiteDatabase d,int old,int now){}
    }
}
