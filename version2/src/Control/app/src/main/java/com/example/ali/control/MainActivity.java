package com.example.ali.control;

import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.View;
import android.view.Menu;
import android.view.MenuItem;
import android.os.StrictMode;

import android.util.Log;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;
import iotcloud.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import android.os.Handler;
import android.content.*;

public class MainActivity extends AppCompatActivity {

    Switch switchButton1, switchButton2, switchButton3, switchButton4, switchButton5;
    TextView textView;
    TextView textView2;

    String switchOn = "Switch is ON";
    String switchOff = "Switch is OFF";


    Table t1 = null;
    Thread thread = null;
    Semaphore mutex = new Semaphore(1);

    boolean didCrash = false;

    private Handler handler = new Handler();
    private Handler handler2 = new Handler();


    private Runnable runnable = new Runnable() {
        @Override
        public void run() {

            if(didCrash)
            {
                return;
            }



            String pingTimerKey = "bulbController";
            IoTString ipingTimerKey = new IoTString(pingTimerKey);

            String pingTimerKey2 = "wemoController";
            IoTString ipingTimerKey2 = new IoTString(pingTimerKey2);

            // Insert custom code here
            try {
                Log.e("Ali:::::", "loop............");
                mutex.acquire();
                t1.update();
                IoTString testValA1 = t1.getCommitted(ipingTimerKey);
                IoTString testValA2 = t1.getCommitted(ipingTimerKey2);
                mutex.release();

                long l1 = 0;
                if(testValA1 != null)
                {
                    String s1 = testValA1.toString();
                    l1 = Long.parseLong(s1);
                }

                long l2 = 0;
                if(testValA2 != null)
                {
                    String s2 = testValA2.toString();
                    l2 = Long.parseLong(s2);
                }

                Log.e("Ali:::::", "S: " + System.currentTimeMillis() + "   " + l1);

                if((System.currentTimeMillis() - l1) > 10000)
                {
                    textView.setText("Partition" + (System.currentTimeMillis() - l1) );
                }
                else if((System.currentTimeMillis() - l2) > 10000)
                {
                    textView.setText("Partition" + (System.currentTimeMillis() - l2) );
                }
                else
                {
                    textView.setText("All Good");
                }
            } catch (Exception e) {

            }


            // Repeat every 2 seconds
//            handler.postDelayed(runnable, 1000);
        }
    };


    int count = 0;

    private Runnable runnable2 = new Runnable() {
        @Override
        public void run() {

            if(didCrash)
            {
                return;
            }


            String pingTimerKey = "bulbController";
            IoTString ipingTimerKey = new IoTString(pingTimerKey);

            String pingTimerKey2 = "wemoController";
            IoTString ipingTimerKey2 = new IoTString(pingTimerKey2);

            String pingTimerKey3 = "sensorController";
            IoTString ipingTimerKey3 = new IoTString(pingTimerKey3);


            String sen1 = "sensor";
            IoTString is1 = new IoTString(sen1);


            // Insert custom code here
            try {
//                Log.e("Ali:::::", "loop............");
                mutex.acquire();
                t1.update();
                IoTString testValA1 = t1.getCommitted(ipingTimerKey);
                IoTString testValA2 = t1.getCommitted(ipingTimerKey2);
                IoTString testValA3 = t1.getCommitted(ipingTimerKey3);

                IoTString testValA4 = t1.getCommitted(is1);

                mutex.release();


                if(testValA4 == null) {
                    textView2.setText("No Values");
                }
                else
                {
                    textView2.setText(testValA4.toString());
                }


                long l1 = 0;
                if(testValA1 != null)
                {
                    String s1 = testValA1.toString();
                    l1 = Long.parseLong(s1);
                }

                long l2 = 0;
                if(testValA2 != null)
                {
                    String s2 = testValA2.toString();
                    l2 = Long.parseLong(s2);
                }

                long l3 = 0;
                if(testValA3 != null)
                {
                    String s3 = testValA3.toString();
                    l3 = Long.parseLong(s3);
                }



                if((System.currentTimeMillis() - l1) > 10000)
                {
                    textView.setText("Partition 1: " + (System.currentTimeMillis() - l1) );
                }
                else if((System.currentTimeMillis() - l2) > 10000)
                {
                    textView.setText("Partition 2: " + (System.currentTimeMillis() - l2) );
                }
                else if((System.currentTimeMillis() - l3) > 10000)
                {
                    textView.setText("Partition 3: " + (System.currentTimeMillis() - l3) );
                }
                else
                {
                    textView.setText("All Good");
                }




            } catch (Exception e) {

            }



            Log.e("Ali::::", "Control Loop: " + count);


            count++;
            count%=3;

            String a1 = "bulb1";
            String a2 = "bulb2";
            String a3 = "bulb3";
            IoTString ia1 = new IoTString(a1);
            IoTString ia2 = new IoTString(a2);
            IoTString ia3 = new IoTString(a3);

            String b1 = "wemo1";
            String b2 = "wemo2";
            IoTString ib1 = new IoTString(b1);
            IoTString ib2 = new IoTString(b2);


            String valueA = "on";
            String valueB = "off";
            IoTString iValueA = new IoTString(valueA);
            IoTString iValueB = new IoTString(valueB);



            // Insert custom code here
            try {

                if(count == 0)
                {
                    mutex.acquire();
                    t1.update();
                    t1.startTransaction();
                    t1.addKV(ia1, iValueA);
                    t1.addKV(ia2, iValueB);
                    t1.addKV(ia3, iValueB);
                    t1.commitTransaction();
                    mutex.release();
                }
                else if(count == 1)
                {
                    mutex.acquire();
                    t1.update();
                    t1.startTransaction();
                    t1.addKV(ia1, iValueB);
                    t1.addKV(ia2, iValueA);
                    t1.addKV(ia3, iValueB);
                    t1.commitTransaction();
                    mutex.release();
                }
                else if(count == 2)
                {
                    mutex.acquire();
                    t1.update();
                    t1.startTransaction();
                    t1.addKV(ia1, iValueB);
                    t1.addKV(ia2, iValueB);
                    t1.addKV(ia3, iValueA);
                    t1.commitTransaction();
                    mutex.release();
                }


            } catch (Exception e) {

            }



            handler2.postDelayed(runnable2, 1000);
        }
    };







    @Override
    protected void onCreate(Bundle savedInstanceState) {

        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);



        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null).show();
            }
        });







            try {
                Log.e("Ali::::", "Here1");
                t1 = new Table("http://dc-6.calit2.uci.edu/test.iotcloud/", "reallysecret", 1000, 6000, MainActivity.this);
                t1.addLocalCommunication(353211, "192.168.2.192", 6000);

                Log.e("Ali::::", "Here2");
                t1.rebuild(); // update
                Log.e("Ali::::", "Here3");

            } catch (Exception e) {

                StringWriter sw = new StringWriter();
                PrintWriter pw = new PrintWriter(sw);
                e.printStackTrace(pw);
                Log.e("ALI::::", sw.toString());

        }


        // Text Box
        textView = (TextView) findViewById(R.id.textView);
        textView2 = (TextView) findViewById(R.id.textView4);


        if(didCrash)
        {
            textView.setText("Error Crashed.....");
        }
        else {


            // Switches
            switchButton1 = (Switch) findViewById(R.id.switch1);
            switchButton2 = (Switch) findViewById(R.id.switch2);
            switchButton3 = (Switch) findViewById(R.id.switch3);
            switchButton4 = (Switch) findViewById(R.id.switch4);
            switchButton5 = (Switch) findViewById(R.id.switch5);


            String a1 = "bulb1";
            String a2 = "bulb2";
            String a3 = "bulb3";
            IoTString ia1 = new IoTString(a1);
            IoTString ia2 = new IoTString(a2);
            IoTString ia3 = new IoTString(a3);

            String b1 = "wemo1";
            String b2 = "wemo2";
            IoTString ib1 = new IoTString(b1);
            IoTString ib2 = new IoTString(b2);


            String valueA = "on";
            String valueB = "off";
            IoTString iValueA = new IoTString(valueA);
            IoTString iValueB = new IoTString(valueB);


            Log.e("Ali::::", "Here");


            switchButton1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean bChecked) {

                    if(didCrash)
                    {
                        return;
                    }

                    try {
                        mutex.acquire();
                        if (bChecked) {


                            try {
                                t1.update();
                                t1.startTransaction();
                                t1.addKV(ia1, iValueA);
                                t1.commitTransaction();
                            } catch (Exception e) {

                            }

                        } else {


                            try {
                                t1.update();
                                t1.startTransaction();
                                t1.addKV(ia1, iValueB);
                                t1.commitTransaction();
                            } catch (Exception e) {

                            }
                        }
                    } catch (Exception e) {

                    }

                    finally {
                        mutex.release();
                    }
                }
            });

            switchButton2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean bChecked) {

                    if(didCrash)
                    {
                        return;
                    }



                    try {
                        mutex.acquire();
                        if (bChecked) {

                            try {
                                t1.update();
                                t1.startTransaction();
                                t1.addKV(ia2, iValueA);
                                t1.commitTransaction();
                            } catch (Exception e) {

                            }

                        } else {

                            try {
                                t1.update();
                                t1.startTransaction();
                                t1.addKV(ia2, iValueB);
                                t1.commitTransaction();
                            } catch (Exception e) {

                            }
                        }
                    } catch (Exception e) {

                    }

                    finally {
                        mutex.release();
                    }
                }
            });

            switchButton3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean bChecked) {

                    if(didCrash)
                    {
                        return;
                    }

                    try {
                        mutex.acquire();
                        if (bChecked) {

                            try {
                                t1.update();
                                t1.startTransaction();
                                t1.addKV(ia3, iValueA);
                                t1.commitTransaction();
                            } catch (Exception e) {

                            }

                        } else {

                            try {
                                t1.update();
                                t1.startTransaction();
                                t1.addKV(ia3, iValueB);
                                t1.commitTransaction();
                            } catch (Exception e) {

                            }
                        }
                    } catch (Exception e) {

                    }

                    finally {
                        mutex.release();
                    }
                }
            });

            switchButton4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean bChecked) {

                    if(didCrash)
                    {
                        return;
                    }

                    try {
                        mutex.acquire();
                        if (bChecked) {

                            try {
                                t1.update();
                                t1.startTransaction();
                                t1.addKV(ib1, iValueA);
                                t1.commitTransaction();
                            } catch (Exception e) {

                            }

                        } else {

                            try {
                                t1.update();
                                t1.startTransaction();
                                t1.addKV(ib1, iValueB);
                                t1.commitTransaction();
                            } catch (Exception e) {

                            }
                        }
                    } catch (Exception e) {

                    }

                    finally {
                        mutex.release();
                    }
                }
            });

            switchButton5.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean bChecked) {

                    if(didCrash)
                    {
                        return;
                    }

                    try {
                        mutex.acquire();

                        if (bChecked) {

                            try {
                                t1.update();
                                t1.startTransaction();
                                t1.addKV(ib2, iValueA);
                                t1.commitTransaction();
                            } catch (Exception e) {

                            }

                        } else {

                            try {
                                t1.update();
                                t1.startTransaction();
                                t1.addKV(ib2, iValueB);
                                t1.commitTransaction();
                            } catch (Exception e) {

                            }
                        }
                    } catch (Exception e) {

                    }

                    finally {
                        mutex.release();
                    }
                }
            });

//            handler.post(runnable);
            handler2.post(runnable2);
        }

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }


}
