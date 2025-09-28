window.__er.save_load_manager = {
    active_file_handle: null,
    save: async (save_as=false) => {
        let objects = Array.from(document.querySelector(".editor-space > .screen").querySelectorAll(".object"));
        let object_data = objects.map(object => object.__er_data);
        let file_data = {
            application_name: "Eyeless Racconn",
            version: window.__er.version,
            objects: object_data,
            scene: {
                package_name: window.__er.scene_manager.package_name.value,
                class_name: window.__er.scene_manager.class_name.value
            }
        };
        let file_content = JSON.stringify(file_data);
        if(window.__er.save_load_manager.active_file_handle == null || save_as){
            window.__er.save_load_manager.active_file_handle = await showSaveFilePicker();
            document.querySelector(".active-file-name").innerText = window.__er.save_load_manager.active_file_handle.name;
        };
        let file_writable_handle = await window.__er.save_load_manager.active_file_handle.createWritable();
        file_writable_handle.write(file_content);
        file_writable_handle.close();
    },
    open: async () => {
        window.__er.save_load_manager.active_file_handle = (await showOpenFilePicker())[0];
        document.querySelector(".active-file-name").innerText = window.__er.save_load_manager.active_file_handle.name;
        let file_content_handle = await window.__er.save_load_manager.active_file_handle.getFile();
        let file_content = await file_content_handle.text();
        file_data = JSON.parse(file_content);
        Array.from(document.querySelector(".editor-space > .screen").querySelectorAll(".object")).forEach(object => window.__er.object_manager.delete(object)); // reset nodes
        file_data.objects.forEach(object_data => {
            let active_object = window.__er.object_manager.new();
            window.__er.object_manager.select(active_object);
            Object.keys(object_data).forEach(component_name => {
                window.__er.object_manager.object_panel[component_name].set(object_data[component_name]);
            });
        });
        Object.keys(file_data?.scene ?? []).forEach(param => {
            __er.scene_manager[param].value = file_data.scene[param];
        });
    }
};
