#!/bin/sh
# Run every input that has no output yet. Each run writes <temperature>K.o beside its input
# and deletes the restart (.r) and source (.s) files MCNP6 also writes.
# Usage: sh run_all.sh [FOLDER ...]   (all folders in inputs/ if none are given)
# The runs use all processors; set TASKS to use fewer.
set -e
cd "$(dirname "$0")"
ulimit -s unlimited
export PATH="$HOME/MCNP/MCNP_CODE/bin:$PATH"
export DATAPATH="${DATAPATH:-$HOME/MCNP/MCNP_DATA}"
[ $# -gt 0 ] || set -- inputs/*/
for folder in "$@"; do
    folder=${folder%/}
    for input in "$folder"/*K.i; do
        name=$(basename "$input" .i)
        if [ -e "$folder/$name.o" ]; then
            echo "skip $input (output exists)"
            continue
        fi
        echo "run  $input  $(date +%H:%M)"
        (cd "$folder" && mcnp6 i="$name.i" n="$name." tasks "${TASKS:-$(nproc)}" > /dev/null)
        rm -f "$folder/$name.r" "$folder/$name.s"
    done
done
