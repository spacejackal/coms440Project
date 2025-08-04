.class public Test6
.super java/lang/Object


.method public static main : ()I
.code stack 2 locals 2
ldc "Enter two integers\n"
invokestatic Method lib440 java2c (Ljava/lang/String;)[C
invokestatic Method lib440 putstring ([C)V
invokestatic Method lib440 getint ()I
dup
istore_0
pop
invokestatic Method lib440 getint ()I
dup
istore_1
pop
iload_0
invokestatic Method lib440 putint (I)V
ldc " + "
invokestatic Method lib440 java2c (Ljava/lang/String;)[C
invokestatic Method lib440 putstring ([C)V
iload_1
invokestatic Method lib440 putint (I)V
ldc " = "
invokestatic Method lib440 java2c (Ljava/lang/String;)[C
invokestatic Method lib440 putstring ([C)V
iload_0
iload_1
iadd
invokestatic Method lib440 putint (I)V
bipush 10
invokestatic Method lib440 putchar (I)I
pop
iconst_0
ireturn
.end code
.end method

.method public <init>()V
.code stack 1 locals 1
aload_0
invokespecial Method java/lang/Object <init> ()V
return
.end code
.end method

.method public static main([Ljava/lang/String;)V
.code stack 2 locals 1
invokestatic Method Test6 main ()I
invokestatic Method java/lang/System exit (I)V
return
.end code
.end method

