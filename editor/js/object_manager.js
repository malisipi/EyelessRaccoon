window.__er = {
    version: [0,0,0,1],
    object_manager: {
        get_new_object_id: () => {
            return "Node_" + ((new Date).getTime().toString(36) + Math.floor(Math.random()*10));
        },
        selected: null,
        select: (div_object=null) => {
            window.__er.object_manager.selected?.removeAttribute("selected");
            if(div_object == null){
                window.__er.object_manager.selected = null;
                window.__er.node_manager.select(null);
                return;
            };

            window.__er.object_manager.selected = div_object;
            div_object.setAttribute("selected", "true");
            window.__er.node_manager.select(div_object.__er_node);
            let assigned_keys = Object.keys(window.__er.object_manager.selected.__er_data);
            Object.keys(window.__er.object_manager.object_panel).forEach(component => {
                if(assigned_keys.includes(component)){
                    window.__er.object_manager.object_panel[component].set(window.__er.object_manager.selected.__er_data[component]);
                } else {
                    window.__er.object_manager.object_panel[component].set_default();
                };
            });
        },
        apply_property_at_view: (object=null, property=null, value=null) => {
            //console.warn([object, property, value]);
            if(object == null) return console.error("Cannot apply property at view, object==null");
            if(property == null) return console.error("Cannot apply property at view, property==null");
            if(value == null) return console.error("Cannot apply property at view, value==null");
            switch(property){
                case "name": {
                    window.__er.node_manager.update_name(object.__er_node);
                    break;
                };
                case "position": {
                    object.style.setProperty("--x", value[0]+"px");
                    object.style.setProperty("--y", value[1]+"px");
                    break;
                };
                case "scale":
                case "size": {
                    let size = window.__er.object_manager.object_panel.size.get();
                    let scale = window.__er.object_manager.object_panel.scale.get();
                    object.style.setProperty("--w", size[0]*scale[0] +"px");
                    object.style.setProperty("--h", size[1]*scale[1] +"px");
                    break;
                };
                case "rotation": {
                    object.style.setProperty("--rz", value+"deg");
                    break;
                };
                case "zindex": {
                    object.style.setProperty("--zindex", value);
                    break;
                };
                case "text": {
                    object.setAttribute("er-text", value);
                    break;
                };
                case "textColor": {
                    object.style.setProperty("--fc", value);
                    break;
                };
                case "textSize": {
                    object.style.setProperty("--fs", value+"px");
                    break;
                };
                case "texture": {
                    if(value == ""){
                        object.style.removeProperty("--image");
                    } else {
                        (async() => {
                            let file_image_url = await window.__er.asset_loader.get_temporary_image_url(value);
                            object.style.setProperty("--image", `url(${file_image_url})`);
                        })();
                    };
                    break;
                };
            };
        },
        new: () => {
            let screen = document.querySelector(".editor-space > .screen");
            let new_object = document.createElement("div");
            new_object.className = "object";
            let def = {x:100, y:100, w:100, h:100};
            new_object.style.setProperty("--x", def.x + "px");
            new_object.style.setProperty("--y", def.y + "px");
            new_object.style.setProperty("--w", def.w + "px");
            new_object.style.setProperty("--h", def.h + "px");
            new_object.__er_data = {
                name: window.__er.object_manager.get_new_object_id(),
                size: [def.w, def.h],
                position: [def.x, def.y]
            };
            let new_node = __er.node_manager.new(new_object);
            new_object.__er_node = new_node;
            screen.append(new_object);
            return new_object;
        },
        clone: (object) => {
            let screen = document.querySelector(".editor-space > .screen");
            let new_object = object.cloneNode();
            new_object.__er_data = structuredClone(object.__er_data);
            new_object.__er_data.name = window.__er.object_manager.get_new_object_id();
            let new_node = __er.node_manager.new(new_object);
            new_object.__er_node = new_node;
            screen.append(new_object);
            window.__er.object_manager.select(new_object);
        },
        delete: (object) => {
            if(object == window.__er.object_manager.selected){
                window.__er.object_manager.selected = null;
            };
            __er.node_manager.delete(object.__er_node);
            object.remove();
        },
        object_panel: {}
    }
};

document.addEventListener("mousedown", (event) => {
    if(event.target.className == "object"){
        window.__er.object_manager.select(event.target);
        let controller = new AbortController();
        let start_move = false;
        let [ix, iy] = window.__er.object_manager.object_panel.position.get().map(x=>Number(x));
        document.addEventListener("mousemove", (event2) => {
            if(Math.abs(event2.clientX-event.clientX)+Math.abs(event2.clientY-event.clientY)>50) start_move = true;
            if(!start_move) return;
            let new_x = ix+event2.clientX-event.clientX;
            let new_y = iy+event2.clientY-event.clientY;
            /* TODO
             * alt: clone object to the pos
             * ctrl: snap to 20px grid
             * shift: snap to 45deg grid
             */
            if(event2.ctrlKey){
                new_x -= new_x%20;
                new_y -= new_y%20;
            };
            window.__er.object_manager.object_panel.position.set([new_x, new_y]);
        }, {signal:controller.signal});
        document.addEventListener("mouseup", (event2) => {
            controller.abort();
        }, {once:true});
    };
});

/*document.addEventListener("wheel", (event) => {
    if(event.target.className == "object"){
        window.__er.object_manager.select(event.target);
        let first_deg = window.__er.object_manager.object_panel.rotation.get();
        let new_deg = (Number(event.deltaY>0)-.5)*2*5; // +/-5deg
        let deg = Number(first_deg[2]) + new_deg;
        window.__er.object_manager.object_panel.rotation.set(first_deg.with(2, deg));
    };
});*/
