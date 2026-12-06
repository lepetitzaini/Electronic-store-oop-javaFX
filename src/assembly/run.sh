#!/bin/sh
set -eu

app_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
data_dir=${XDG_DATA_HOME:-"$HOME/.local/share"}/electronic-store
mkdir -p -- "$data_dir/src/dao"
cd -- "$data_dir"
exec java --module-path "$app_dir/lib" --add-modules javafx.controls \
    -cp "$app_dir/electronic-store.jar" main.Main "$@"
