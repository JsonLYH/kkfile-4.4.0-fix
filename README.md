# 打包基础镜像
![img_1.png](img_1.png)
# 打包kkFileView-4.4.0.tar.gz
![img_2.png](img_2.png)
## 在项目根目录输入打包命令
```java
mvn clean package "-Dmaven.test.skip=true"
```
## 打包完成后在target目录下即可找到kkFileView-4.4.0.tar.gz
![img_3.png](img_3.png)
## 把kkFileView-4.4.0.tar.gz移动到项目根目录
![img_4.png](img_4.png)
# 打包kkFileView镜像启动即可
前面已经打包好基础镜像（kkfileview-base）、kkFileView-4.4.0.tar.gz，现在只需要基于基础镜像打包kkFileView镜像即可
```java
docker build -t kkfileview:4.4.0 .
```
或者点这里，也可以进行镜像构建
![img_5.png](img_5.png)