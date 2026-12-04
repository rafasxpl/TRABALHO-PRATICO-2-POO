mkdir -p out
find . -name "*.java" > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
export _JAVA_AWT_WM_NONREPARENTING=1