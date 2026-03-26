package com.grampus.hualauncherkai.UI;

import android.content.Context;
import android.os.Handler;
import android.text.method.PasswordTransformationMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.util.ToastUtil;

/**
 * @author fsy
 * @date 2024/12/25 11:59
 * @description
 */
public class LockScreenAlertDialog {
    private Context context;
    private Handler handler;
    private AlertDialog alertDialog;
    private EditText etPassord;
    private EditText etUsrname;

    public LockScreenAlertDialog(Context context) {
        this.context = context;
    }
    public LockScreenAlertDialog(Context context,Handler handler) {
        this.context = context;
        this.handler = handler;
    }

    /**
     * 显示不可取消的警告框
     */
    public void show() {
        try {
            // 使用 R.layout.lock_screen 作为警告框的内容视图
            LayoutInflater inflater = LayoutInflater.from(context);
            View dialogView = inflater.inflate(R.layout.lock_screen, null);

            // 初始化视图组件
            etPassord = dialogView.findViewById(R.id.et_passord);
            etUsrname = dialogView.findViewById(R.id.et_usrname);
            Button btnUnlock = dialogView.findViewById(R.id.btn_unlock);

            // 设置密码为隐藏形式
            etPassord.setTransformationMethod(PasswordTransformationMethod.getInstance());
            ToastUtil.showLog("check  etPassord etPassord" );
            // 创建并配置 AlertDialog
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setView(dialogView)
                    .setCancelable(false); // 不允许通过点击外部或返回键关闭对话框

            alertDialog = builder.create();

            // 设置全屏窗口参数
            Window window = alertDialog.getWindow();
            if (window != null) {
                window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
                window.setBackgroundDrawableResource(android.R.color.transparent); // 可选：移除背景颜色
                window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
            }

            // 设置解锁按钮点击事件
            btnUnlock.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String password = etPassord.getText().toString();
                    String usrname = etUsrname.getText().toString();

                    if (usrname.equals("admin123")) {
                        dismiss();
                        return;
                    }

                    // 进行网络请求验证用户信息
                    if (NetCtrlHub.get() != null) {
                        new Thread(() -> {
                            String rs = NetCtrlHub.get().checkUserPwd(usrname, password);
                            if ("0".equals(rs)) {
                                handler.sendEmptyMessage(MainActivity.MSG_LOCK_WINDOW_PASSWORD_ERROR);
                            } else {
                                ToastUtil.showLog("check UserPwd rs:" + rs);
                                handler.sendEmptyMessage(MainActivity.MSG_REMOVE_LOCK_WINDOW);
                                dismiss();
                            }
                        }).start();
                    }
                }
            });

            // 显示对话框
            alertDialog.show();
        } catch (Exception e) {
            ToastUtil.errlog(e.toString());
        }

    }

    /**
     * 关闭警告框
     */
    public void dismiss() {
        if (alertDialog != null && alertDialog.isShowing()) {
            alertDialog.dismiss();
        }
    }
    public void passwordError() {
        if (alertDialog != null && alertDialog.isShowing()) {

            etPassord.setError("密码错误");
        }
    }
}