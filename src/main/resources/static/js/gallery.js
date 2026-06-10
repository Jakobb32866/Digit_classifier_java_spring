const gallery = document.getElementById("gallery");
const countEl = document.getElementById("count");
const sortSel = document.getElementById("sort");

function bitsFromString(s) {
    return s.split("").map(Number);
}

function miniHTML(b) {
    return `<div class="mini">` + b.map(v => `<i class="${v ? "on" : ""}"></i>`).join("") + `</div>`;
}

function getSortParams() {
    switch (sortSel.value) {
        case "label-asc":  return "sortBy=label&direction=asc";
        case "label-desc": return "sortBy=label&direction=desc";
        case "new":        return "sortBy=id&direction=desc";
        case "old":        return "sortBy=id&direction=asc";
        default:           return "";
    }
}

async function render() {
    const params = getSortParams();
    const url = params ? `/data?${params}` : "/data";
    let samples;
    try {
        samples = await fetch(url).then(r => r.json());
    } catch (err) {
        console.error("Błąd pobierania próbek:", err);
        return;
    }

    gallery.innerHTML = "";
    samples.forEach(s => {
        const b = bitsFromString(s.pixelData);
        const card = document.createElement("div");
        card.className = "card-item";
        card.innerHTML = `
            <div class="card-actions">
                <div class="icon-btn edit" title="Edytuj">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                        <path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/>
                    </svg>
                </div>
                <div class="icon-btn del" title="Usuń">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                        <path d="M3 6h18M8 6V4h8v2m-1 0v14H9V6"/>
                    </svg>
                </div>
            </div>
            <div class="thumb">${miniHTML(b)}</div>
            <div class="card-foot">
                <span class="badge">${s.label}</span>
                <span class="id">#${String(s.id).padStart(3, "0")}</span>
            </div>`;

        card.querySelector(".del").addEventListener("click", async () => {
            try {
                await fetch(`/data/${s.id}`, { method: "DELETE" });
                render();
            } catch (err) {
                console.error("Błąd usuwania:", err);
            }
        });

        card.querySelector(".edit").addEventListener("click", () => {
            document.dispatchEvent(new CustomEvent("openModal", {
                detail: { ...s, bits: bitsFromString(s.pixelData) }
            }));
        });

        gallery.appendChild(card);
    });
    countEl.textContent = samples.length;
}

sortSel.addEventListener("change", render);
render();

const collapseBtn = document.getElementById("collapseBtn");
collapseBtn.addEventListener("click", () => {
    const collapsed = gallery.classList.toggle("hidden");
    collapseBtn.classList.toggle("collapsed", collapsed);
    collapseBtn.setAttribute("aria-expanded", String(!collapsed));
});

document.addEventListener("modalSaved", async e => {
    const { editId, label, pixelBits } = e.detail;
    const pixelData = pixelBits.join("");
    try {
        if (editId) {
            await fetch(`/data/${editId}`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ label, pixelData })
            });
        } else {
            await fetch("/data", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ label, pixelData })
            });
        }

        render();
    } catch (err) {
        console.error("Błąd zapisu próbki:", err);
    }
});

document.getElementById("addBtn").addEventListener("click", () => {
    document.dispatchEvent(new CustomEvent("openModal", { detail: null }));
});