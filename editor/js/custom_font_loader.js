window.__er.font_loader = {
    load: async () => {
        document.querySelector("#custom-font").innerHTML = `
        @font-face {
            font-family: "LoadedCustom";
            src: url(${await __er.asset_loader.load_file_and_get_url()});
        }
        .editor-space .screen * {
            font-family: "LoadedCustom", "Fira Sans" !important
        }
        `;
    }
}
