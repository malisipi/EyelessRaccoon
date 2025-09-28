(async ()=>{
    let div_object_panel = document.querySelector(".panels .object.panel");
    let object = await fetch("./specs/object.json");
    let object_model = await object.json();
    object_model.forEach(section => {
        if(section.type !== "section"){
            return console.error(`Unknown type \`${section.type}\` inside sections`);
        };

        let div_section = document.createElement("div");
        div_section.className = "section";
        let div_section_label = document.createElement("div");
        div_section_label.className = "label";
        div_section_label.innerText = section.label;
        div_section.append(div_section_label);
        div_object_panel.append(div_section);

        section.components.forEach(component => {
            let div_component = document.createElement("div");
            div_component.className = "component";
            let div_component_label = document.createElement("div");
            div_component_label.className = "label";
            div_component_label.innerText = component.label;
            div_component.append(div_component_label);
            div_section.append(div_component);
            let div_component_input = document.createElement("div");
            div_component_input.className = "input";
            div_component.setAttribute("data-type", component.data_type);
            //console.warn([component.label, component.data_type]);
            if(window.__er.object_keys_and_data_types == null) window.__er.object_keys_and_data_types = {};
            window.__er.object_keys_and_data_types[component.mounted_as] = component.data_type;
            if(component.data_type.startsWith("vec")){ // vector def
                let vector_len = Number(component.data_type.replace("vec", "").match(/^[0-9]+/g));
                let vector_type = component.data_type.replace(/^vec[0-9]+/g,"");
                if(![2,3,4].includes(vector_len) || !["bool", "byte", "short", "float", "int", "long"].includes(vector_type))
                    return console.error(`Unknown vector type \`${component.data_type}\``);
                const __vector_pos = ["x", "y", "z", "w"];
                let inputs = [];
                for(let i=0;i<vector_len;i++){
                    div_component_input.append(__vector_pos[i].toUpperCase());
                    let input = document.createElement("input");
                    input.type = (vector_type == "bool")?"checkbox":"number";
                    inputs.push(input);
                    div_component_input.append(input);
                };
                window.__er.object_manager.object_panel[component.mounted_as] = {
                    get: () => {
                        return inputs.map(input=>(vector_type == "bool")?input.checked:input.value);
                    },
                    set: (new_value, is_resetting=false) => {
                        if(new_value.length != vector_len) return console.error(`Vector length and data length is not equal ${vector_len}!=${new_value.length}`);
                        for(let i=0;i<vector_len;i++){
                            if(vector_type == "bool"){
                                inputs[i].checked = Boolean(new_value[i]);
                            } else {
                                inputs[i].value = new_value[i];
                            };
                        };
                        if(!is_resetting){
                            window.__er.object_manager.selected.__er_data[component.mounted_as] = new_value;
                            window.__er.object_manager.apply_property_at_view(window.__er.object_manager.selected, component.mounted_as, new_value);
                        };
                    },
                    set_default: () => {
                        window.__er.object_manager.object_panel[component.mounted_as].set(JSON.parse(component.value_default), true);
                    }
                };
                inputs.forEach(input => input.addEventListener("input", () => {
                    window.__er.object_manager.object_panel[component.mounted_as].set(window.__er.object_manager.object_panel[component.mounted_as].get());
                }));
            } else if(component.data_type.startsWith("function")){ // function, its string
                let input = document.createElement("input");
                input.type = "text";
                div_component_input.append(input);
                window.__er.object_manager.object_panel[component.mounted_as] = {
                    get: () => {
                        return input.value;
                    },
                    set: (new_value, is_resetting=false) => {
                        input.value = new_value;
                        if(!is_resetting){
                            window.__er.object_manager.selected.__er_data[component.mounted_as] = new_value;
                            window.__er.object_manager.apply_property_at_view(window.__er.object_manager.selected, component.mounted_as, new_value);
                        };
                    },
                    set_default: () => {
                        window.__er.object_manager.object_panel[component.mounted_as].set(component.value_default, true);
                    }
                };
                input.addEventListener("input", () => {
                    window.__er.object_manager.object_panel[component.mounted_as].set(window.__er.object_manager.object_panel[component.mounted_as].get());
                })
            } else { // basic types
                let input = document.createElement("input");
                input.type = (component.data_type == "bool")?"checkbox":(component.data_type == "string")?"text":"number";
                div_component_input.append(input);
                window.__er.object_manager.object_panel[component.mounted_as] = {
                    get: () => {
                        return (component.data_type == "bool")?input.checked:input.value;
                    },
                    set: (new_value, is_resetting=false) => {
                        if(component.data_type == "bool"){
                            input.checked = Boolean(JSON.parse(new_value));
                        } else {
                            input.value = new_value;
                        };
                        if(!is_resetting){
                            window.__er.object_manager.selected.__er_data[component.mounted_as] = new_value;
                            window.__er.object_manager.apply_property_at_view(window.__er.object_manager.selected, component.mounted_as, new_value);
                        };
                    },
                    set_default: () => {
                        window.__er.object_manager.object_panel[component.mounted_as].set(component.value_default, true);
                    }
                };
                input.addEventListener("input", () => {
                    window.__er.object_manager.object_panel[component.mounted_as].set(window.__er.object_manager.object_panel[component.mounted_as].get());
                })
            };
            window.__er.object_manager.object_panel[component.mounted_as].set_default();
            div_component.append(div_component_input);
        });
    });
})();
