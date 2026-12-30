#!/bin/sh
# results of a self-test log: failures, the last line and anything that crashed
grep -a -E "SELFTEST\] (FAIL|DONE)|/FATAL|went wrong|BUILD FAILED|Mixin apply.*failed|InvalidInjection|Exception in|Incompatible mods|Crash report" "$1" | cut -c1-420 | head -${2:-60}
echo "passes: $(grep -a -c 'SELFTEST\] PASS' "$1")"
