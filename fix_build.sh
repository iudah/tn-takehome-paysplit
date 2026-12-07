#!/usr/bin/env bash
# fix_build.sh [project-root]
#
# Repairs compile errors left over from rescue.sh:
#   1. Unresolved 'PaySplitApi' — mangled imports/call sites
#   2. Unresolved 'data'          — broken import lines
#   3. Unresolved 'Icon'          — missing material3.Icon import in HomeScreen
#   4. Unresolved 'scan_linear'   — missing compose-resources import (or asset)
#
# Idempotent. Backs up every touched file. Prints a verification table.

set -euo pipefail

ROOT="${1:-.}"
cd "$ROOT"

# ---------------------------------------------------------------------------
# Locate files
# ---------------------------------------------------------------------------
echo "==> Locating source files..."
find_src() {
    find . -name "$1" -not -path "*/build/*" -not -path "*/.gradle/*" 2>/dev/null | head -1
}

MAIN_CONTENT=$(find_src "MainContent.kt")
HOME_SCREEN=$(find_src "HomeScreen.kt")

for f in "$MAIN_CONTENT" "$HOME_SCREEN"; do
    if [ -z "$f" ] || [ ! -f "$f" ]; then
        echo "ERROR: required source file not found. Run from the project root." >&2
        exit 1
    fi
done

echo "    MainContent: $MAIN_CONTENT"
echo "    HomeScreen:  $HOME_SCREEN"

# ---------------------------------------------------------------------------
# Backup
# ---------------------------------------------------------------------------
STAMP=$(date +%Y%m%d_%H%M%S)
BACKUP=".rescue_backup_$STAMP"
mkdir -p "$BACKUP"
cp "$MAIN_CONTENT" "$BACKUP/"
cp "$HOME_SCREEN" "$BACKUP/"
echo "==> Backups in $BACKUP"

# ---------------------------------------------------------------------------
# Helpers
# ---------------------------------------------------------------------------
dedup_imports() {
    # Keep only the first occurrence of each import line.
    awk '
        /^import / { if (seen[$0]++) next; print; next }
        { print }
    ' "$1" > "$1.tmp" && mv "$1.tmp" "$1"
}

ensure_import() {
    # Insert `import_line` into `file` if referenced but not present.
    local file="$1" import_line="$2"
    grep -qF "$import_line" "$file" && return 0

    local last_data first_import
    last_data=$(grep -n '^import ng\.tnbuild\.takehome\.paysplit\.data\.' "$file" | tail -1 | cut -d: -f1 || true)
    if [ -n "${last_data:-}" ]; then
        sed -i "${last_data}a\\
$import_line" "$file"
        return 0
    fi

    first_import=$(grep -n '^import ' "$file" | head -1 | cut -d: -f1 || true)
    if [ -n "${first_import:-}" ]; then
        sed -i "${first_import}a\\
$import_line" "$file"
        return 0
    fi
    echo "    WARN: could not add import to $file" >&2
    return 1
}

# ---------------------------------------------------------------------------
# Fix 1: rename PaySplitApi -> FakeBackend everywhere (word boundary)
# ---------------------------------------------------------------------------
echo "==> Fix 1: PaySplitApi -> FakeBackend"
perl -i -pe 's/\bPaySplitApi\b/FakeBackend/g' "$MAIN_CONTENT"
perl -i -pe 's/\bPaySplitApi\b/FakeBackend/g' "$HOME_SCREEN"

# ---------------------------------------------------------------------------
# Fix 2: dedupe imports (covers the case where both were imported)
# ---------------------------------------------------------------------------
echo "==> Fix 2: dedupe imports"
dedup_imports "$MAIN_CONTENT"
dedup_imports "$HOME_SCREEN"

# ---------------------------------------------------------------------------
# Fix 3: ensure FakeBackend is imported wherever it is referenced
# ---------------------------------------------------------------------------
echo "==> Fix 3: ensure FakeBackend import"
ensure_import "$MAIN_CONTENT" "import ng.tnbuild.takehome.paysplit.data.FakeBackend"
ensure_import "$HOME_SCREEN"  "import ng.tnbuild.takehome.paysplit.data.FakeBackend"

# ---------------------------------------------------------------------------
# Fix 4: HomeScreen missing Icon + scan_linear imports
# ---------------------------------------------------------------------------
echo "==> Fix 4: HomeScreen Icon/scan_linear imports"
if grep -qE '\bIcon\(' "$HOME_SCREEN" && ! grep -q 'import androidx\.compose\.material3\.Icon' "$HOME_SCREEN"; then
    ensure_import "$HOME_SCREEN" "import androidx.compose.material3.Icon"
    dedup_imports "$HOME_SCREEN"
fi

SCAN_ASSET=$(find . -name 'scan_linear.xml' -not -path '*/build/*' 2>/dev/null | head -1 || true)
if grep -q 'scan_linear' "$HOME_SCREEN"; then
    if [ -n "$SCAN_ASSET" ]; then
        echo "    scan_linear asset found: $SCAN_ASSET"
        ensure_import "$HOME_SCREEN" "import paysplit.shared.generated.resources.scan_linear"
        dedup_imports "$HOME_SCREEN"
    else
        echo "    scan_linear asset MISSING — replacing BellIcon with Canvas version"
        if command -v python3 >/dev/null 2>&1; then
            python3 - "$HOME_SCREEN" << 'PY'
import sys, re
path = sys.argv[1]
src = open(path).read()
new_bell = '''@Composable
private fun BellIcon(modifier: Modifier = Modifier) {
    Box(modifier = Modifier.size(48.dp).background(Colors.Gray700, CircleShape), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val c = Color.White
            val s = 1.6.dp.toPx()
            drawArc(
                color = c,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(size.width * 0.18f, size.height * 0.18f),
                size = Size(size.width * 0.64f, size.height * 0.64f),
                style = Stroke(width = s, cap = StrokeCap.Round),
            )
            drawLine(c, Offset(size.width * 0.10f, size.height * 0.72f), Offset(size.width * 0.90f, size.height * 0.72f), strokeWidth = s, cap = StrokeCap.Round)
            drawCircle(c, radius = size.width * 0.08f, center = Offset(size.width * 0.50f, size.height * 0.86f))
        }
    }
}'''
pat = re.compile(r'@Composable\s+private\s+fun\s+BellIcon\s*\([^)]*\)\s*\{(?:[^{}]|\{(?:[^{}]|\{[^{}]*\})*\})*\}', re.DOTALL)
if pat.search(src):
    src = pat.sub(new_bell, src, count=1)
    open(path, 'w').write(src)
    print("    -> BellIcon replaced")
else:
    print("    -> WARN: could not locate BellIcon; fix manually")
PY
        else
            echo "    ERROR: python3 not available; fix BellIcon manually" >&2
        fi
    fi
fi

# ---------------------------------------------------------------------------
# Fix 5: remove any malformed `import ng.tnbuild.takehome.paysplit.data` lines
# ---------------------------------------------------------------------------
echo "==> Fix 5: cleanup malformed imports"
for f in "$MAIN_CONTENT" "$HOME_SCREEN"; do
    perl -i -ne 'print unless /^import\s+ng\.tnbuild\.takehome\.paysplit\.data\s*$/' "$f"
done

# ---------------------------------------------------------------------------
# Verify
# ---------------------------------------------------------------------------
echo ""
echo "==> Verification"
FAILED=0

check() {
    local desc="$1"; shift
    if "$@" >/dev/null 2>&1; then
        echo "    OK   $desc"
    else
        echo "    FAIL $desc"
        FAILED=1
    fi
}

check "no PaySplitApi in MainContent"             bash -c "! grep -q 'PaySplitApi' '$MAIN_CONTENT'"
check "no PaySplitApi in HomeScreen"              bash -c "! grep -q 'PaySplitApi' '$HOME_SCREEN'"
check "FakeBackend imported in MainContent"       grep -q 'import ng.tnbuild.takehome.paysplit.data.FakeBackend' "$MAIN_CONTENT"
check "FakeBackend imported in HomeScreen"        grep -q 'import ng.tnbuild.takehome.paysplit.data.FakeBackend' "$HOME_SCREEN"

if grep -qE '\bIcon\(' "$HOME_SCREEN"; then
    check "Icon import in HomeScreen"             grep -q 'import androidx.compose.material3.Icon' "$HOME_SCREEN"
fi
if grep -q 'scan_linear' "$HOME_SCREEN" && [ -n "$SCAN_ASSET" ]; then
    check "scan_linear import in HomeScreen"      grep -q 'import paysplit.shared.generated.resources.scan_linear' "$HOME_SCREEN"
fi

echo ""
if [ "$FAILED" = "1" ]; then
    echo "Some checks failed. Inspect the files or restore from $BACKUP"
    echo "    cp $BACKUP/MainContent.kt $MAIN_CONTENT"
    echo "    cp $BACKUP/HomeScreen.kt  $HOME_SCREEN"
    exit 1
fi

echo "==> All checks passed. Build with:"
echo "    ./gradlew :shared:compileAndroidMain --no-daemon"
echo "    # then: ./gradlew :androidApp:installDebug"
echo ""
echo "==> Rollback:"
echo "    cp $BACKUP/MainContent.kt $MAIN_CONTENT"
echo "    cp $BACKUP/HomeScreen.kt  $HOME_SCREEN"
