window.__er.asset_loader = {
    asset_folder: null,
    asset_pointers: {},
    research_folder: async (directory_handle, location="") => {
        for await(const entry of directory_handle.entries()){
            let handle = entry[1];
            let handle_path = ((location=="")?"":location+"/")+handle.name;
            if(handle.kind == "file") {
                window.__er.asset_loader.node_manager.new(handle_path);
                window.__er.asset_loader.asset_pointers[handle_path] = handle;
            } else {
                await window.__er.asset_loader.research_folder(handle, handle_path);
            };
        };
    },
    open_folder: async () => {
        window.__er.asset_loader.node_manager.clear();
        directory_handle = await showDirectoryPicker();
        await window.__er.asset_loader.research_folder(directory_handle);
        await window.__er.asset_loader.load_missing_assets();
    },
    load_missing_assets: async () => {
        let objects = Array.from(document.querySelector(".editor-space .screen").querySelectorAll(".object"));
        objects.forEach(async object => {
            let texture_path = object?.__er_data?.texture;
            if(!!texture_path){
                let file_image_url = await window.__er.asset_loader.get_temporary_image_url(texture_path);
                object.style.setProperty("--image", `url(${file_image_url})`);
            };
        });
    },
    get_temporary_image_url: async (texture_path) => { // This url is created only for temporary to load, auto-deleted by timeout. You need to use the url when created as is.
        let asset_pointer = window.__er.asset_loader.asset_pointers[texture_path];
        if(!asset_pointer) return "../assets/missing.webp";

        let file = await asset_pointer.getFile();
        if(!file.type.startsWith("image/")){
            console.error("This file is not an image file");
            return "./assets/missing.webp";
        };
        let file_image_url = URL.createObjectURL(file);
        setTimeout(() => {
            URL.revokeObjectURL(file_image_url);
        }, 750);
        return file_image_url;
    },
    load_file_and_get_url: async (texture_path) => {
        let asset_pointer = (await showOpenFilePicker())[0];

        let file = await asset_pointer.getFile();
        let file_url = URL.createObjectURL(file);
        return file_url;
    }
};

window.__er.asset_loader.node_manager = {
    selected: null,
    new: (file_name) => {
        let new_node = document.createElement("div");
        new_node.className = "child";
        let node_panel = document.querySelector(".assets.panel");
        new_node.innerText = file_name;
        new_node.addEventListener("click", () => {
            navigator.clipboard.writeText(file_name);
        });
        node_panel.append(new_node);
        return new_node;
    },
    clear: () => {
        let node_panel = document.querySelector(".assets.panel");
        Array.from(node_panel.querySelectorAll(".child")).forEach(child => child.remove());
    }
};
