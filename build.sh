#!/bin/bash
# ============================================================
# build.sh – Compiles the Hotel Management System and creates
#             a runnable JAR with SQLite JDBC bundled.
# ============================================================
set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$PROJECT_DIR/src"
OUT_DIR="$PROJECT_DIR/out"
LIB_DIR="$PROJECT_DIR/lib"
JAR_NAME="HotelManagement.jar"

echo "==> Creating output directories..."
mkdir -p "$OUT_DIR" "$LIB_DIR"

# ── Download SQLite JDBC if not present ──────────────────────
SQLITE_JAR="$LIB_DIR/sqlite-jdbc-3.45.1.0.jar"
if [ ! -f "$SQLITE_JAR" ]; then
    echo "==> Downloading SQLite JDBC driver..."
    # Try wget, fall back to curl
    wget -q -O "$SQLITE_JAR" \
      "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar" \
    || curl -sSL -o "$SQLITE_JAR" \
      "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar"
    echo "    Saved to $SQLITE_JAR"
else
    echo "==> SQLite JDBC already present."
fi

# ── Compile ──────────────────────────────────────────────────
echo "==> Compiling Java sources..."
find "$SRC_DIR" -name "*.java" > "$OUT_DIR/sources.txt"
javac -encoding UTF-8 -cp "$SQLITE_JAR" -d "$OUT_DIR" @"$OUT_DIR/sources.txt"
echo "    Compiled successfully."

# ── Manifest ─────────────────────────────────────────────────
cat > "$OUT_DIR/MANIFEST.MF" <<EOF
Manifest-Version: 1.0
Main-Class: hotel.ui.HotelApp
Class-Path: lib/sqlite-jdbc-3.45.1.0.jar
EOF

# ── Package JAR ──────────────────────────────────────────────
echo "==> Packaging JAR..."
cd "$OUT_DIR"
jar cfm "$PROJECT_DIR/$JAR_NAME" MANIFEST.MF -C . .
echo "    Created: $PROJECT_DIR/$JAR_NAME"

echo ""
echo "============================================"
echo " BUILD SUCCESSFUL!"
echo " Run the app with:"
echo "   java -jar $PROJECT_DIR/$JAR_NAME"
echo " (The SQLite JDBC jar must be in ./lib/)"
echo "============================================"
