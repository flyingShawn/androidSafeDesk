package com.grampus.hualauncherkai.util;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.List;

public class SandBoxPolicyReflect {

    private static final String TAG = "SandBoxPolicyReflect";
    private static final String CLASS_NAME = "com.grampus.hualauncherkai.island.util.SandBoxPolicy";

    /**
     * 反射调用 setRestrictions 方法
     *
     * @param context          上下文
     * @param disableCopyPaste 是否禁止跨资料复制粘贴
     * @param disableShareInto 是否禁止个人向工作分享
     * @return true 表示调用成功（方法存在且返回 true），false 表示失败或方法不存在
     */
    public static boolean setRestrictions(Context context, boolean disableCopyPaste, boolean disableShareInto) {
        try {
            Class<?> clazz = Class.forName(CLASS_NAME);
            Method method = clazz.getMethod("setRestrictions", Context.class, boolean.class, boolean.class);
            Object result = method.invoke(null, context, disableCopyPaste, disableShareInto);
            return result instanceof Boolean && (Boolean) result;
        } catch (ClassNotFoundException e) {
            Log.d(TAG, "SandBoxPolicy 类不存在，当前变体可能不支持该功能");
        } catch (NoSuchMethodException e) {
            Log.e(TAG, "方法 setRestrictions 不存在", e);
        } catch (Exception e) {
            Log.e(TAG, "反射调用失败", e);
        }
        return false;
    }

    /**
     * 反射获取 fixedPackageNames 列表（如果类存在）
     *
     * @return 包名列表，如果类不存在则返回空列表（不可变）
     */
    public static List<String> getFixedPackageNames() {
        try {
            Class<?> clazz = Class.forName(CLASS_NAME);
            Object fieldValue = clazz.getField("fixedPackageNames").get(null);
            if (fieldValue instanceof List) {
                return (List<String>) fieldValue;
            }
        } catch (ClassNotFoundException e) {
            Log.d(TAG, "SandBoxPolicy 类不存在");
        } catch (Exception e) {
            Log.e(TAG, "反射获取字段失败", e);
        }
        return Collections.emptyList();
    }

    public static void setFixedPackageNames(List<String> newList) {
        try {
            Class<?> clazz = Class.forName(CLASS_NAME);
            Method method = clazz.getMethod("setFixedPackageNames", List.class);
            method.invoke(null, newList); // 静态方法，第一个参数为 null
            Log.d(TAG, "setFixedPackageNames 调用成功，新列表: " + newList);
        } catch (ClassNotFoundException e) {
            Log.d(TAG, "SandBoxPolicy 类不存在，无法调用");
        } catch (NoSuchMethodException e) {
            Log.e(TAG, "方法 setFixedPackageNames 不存在", e);
        } catch (Exception e) {
            Log.e(TAG, "反射调用 setFixedPackageNames 失败", e);
        }
    }

    public static void setApkPackages(List<String> newList) {
        try {
            Class<?> clazz = Class.forName(CLASS_NAME);
            Method method = clazz.getMethod("setApkPackages", List.class);
            method.invoke(null, newList);
            Log.d(TAG, "setApkPackages 调用成功，新列表: " + newList);
        } catch (ClassNotFoundException e) {
            Log.d(TAG, "SandBoxPolicy 类不存在，无法调用");
        } catch (NoSuchMethodException e) {
            Log.e(TAG, "方法 setApkPackages 不存在", e);
        } catch (Exception e) {
            Log.e(TAG, "反射调用 setApkPackages 失败", e);
        }
    }

    public static void setUrlViaReflection(String url) {
        try {
            Class<?> clazz = Class.forName("com.grampus.hualauncherkai.island.util.SandBoxPolicy");
            Method setUrlMethod = clazz.getMethod("setUrl", String.class);
            setUrlMethod.invoke(null, url);
            Log.d("Reflect", "szUrl 设置成功: " + url);
        } catch (ClassNotFoundException e) {
            Log.e("Reflect", "SandBoxPolicy 类不存在", e);
        } catch (NoSuchMethodException e) {
            Log.e("Reflect", "setUrl 方法不存在", e);
        } catch (Exception e) {
            Log.e("Reflect", "反射调用失败", e);
        }
    }

    public static void downloadSandboxApksReflection() {
        try {
            Class<?> clazz = Class.forName("com.grampus.hualauncherkai.island.util.SandBoxPolicy");
            Method method = clazz.getMethod("downloadSandboxApks");
            method.invoke(null);
            Log.d("Reflect", "downloadSandboxApks 调用成功");
        } catch (ClassNotFoundException e) {
            Log.e("Reflect", "SandBoxPolicy 类不存在", e);
        } catch (NoSuchMethodException e) {
            Log.e("Reflect", "downloadSandboxApks 方法不存在", e);
        } catch (Exception e) {
            Log.e("Reflect", "反射调用失败", e);
        }
    }
}