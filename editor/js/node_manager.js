window.__er.node_manager = {
    selected: null,
    new: (connected_object) => {
        let new_node = document.createElement("div");
        new_node.className = "child";
        new_node.__er_object = connected_object;
        let node_panel = document.querySelector(".panel.nodes");
        new_node.innerText = connected_object.__er_data.name;
        new_node.addEventListener("click", () => {
            window.__er.object_manager.select(connected_object);
        });
        node_panel.append(new_node);
        return new_node;
    },
    delete: (node) => {
        node.remove();
    },
    update_name: (node) => {
        node.innerText = node.__er_object.__er_data.name;
    },
    select: (node=null) => {
        window.__er.node_manager.selected?.removeAttribute("selected");
        if(node == null) {
            window.__er.node_manager.selected = null;
            return;
        };
        node.setAttribute("selected", true);
        window.__er.node_manager.selected = node;
    },
    move_down: () => {
        let selected = document.querySelector(".panel.nodes [selected]");
        if(selected != null){
            if(selected?.nextSibling?.className?.includes("child")){
                selected.nextSibling.insertAdjacentElement("afterEnd", selected);

                let selected_object = document.querySelector(".editor-space .screen .object[selected]");
                selected_object.nextSibling.insertAdjacentElement("afterEnd", selected_object);
            }
        };
    },
    move_up: () => {
        let selected = document.querySelector(".panel.nodes [selected]");
        if(selected != null){
            if(selected?.previousSibling?.className?.includes("child")){
                selected.previousSibling.insertAdjacentElement("beforeBegin", selected);

                let selected_object = document.querySelector(".editor-space .screen .object[selected]");
                selected_object.previousSibling.insertAdjacentElement("beforeBegin", selected_object);
            }
        };
    }
};
