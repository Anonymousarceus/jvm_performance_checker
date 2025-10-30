# Quick Setup - Install Maven

Your system has:
✅ Java 19 installed
❌ Maven NOT installed

## Option 1: Install Maven (Recommended)

### Download Maven:
1. Go to: https://maven.apache.org/download.cgi
2. Download: apache-maven-3.9.5-bin.zip
3. Extract to: C:\Program Files\Apache\maven
4. Add to PATH:
   - Open "Environment Variables"
   - Add to Path: C:\Program Files\Apache\maven\bin
   - Restart PowerShell

### After installing, run:
```powershell
cd C:\Users\gamer\Desktop\ko
mvn clean package
```

## Option 2: Use Pre-compiled Version (Quick Test)

Since this is a demonstration project, I can help you compile it manually:

```powershell
cd C:\Users\gamer\Desktop\ko

# Create directories
New-Item -ItemType Directory -Force -Path target\classes
New-Item -ItemType Directory -Force -Path target\lib

# This would require downloading all dependencies manually
# which is why Maven is strongly recommended
```

## Option 3: Download Maven Portable (No Installation)

1. Download: https://maven.apache.org/download.cgi (Binary zip)
2. Extract to: C:\Users\gamer\Desktop\maven
3. Use full path:

```powershell
cd C:\Users\gamer\Desktop\ko
C:\Users\gamer\Desktop\maven\bin\mvn.cmd clean package
```

## Recommended: Install Maven Properly

**Windows Quick Install:**
```powershell
# Using Chocolatey (if you have it)
choco install maven

# Or using Scoop (if you have it)
scoop install maven

# Or download manually from:
# https://maven.apache.org/download.cgi
```

After Maven is installed, you can build and run:

```powershell
cd C:\Users\gamer\Desktop\ko
mvn clean package
java -jar target\jvm-profiler-1.0.0-jar-with-dependencies.jar
```

## Need Help?

If you need help installing Maven, let me know and I can guide you through it step by step!
