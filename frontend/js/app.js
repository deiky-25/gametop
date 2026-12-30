/* =========================================================
   GameTop — interaksi front-end (vanilla JS, tanpa library)
   ========================================================= */
(() => {
  "use strict";
  const $ = (s, el = document) => el.querySelector(s);
  const $$ = (s, el = document) => [...el.querySelectorAll(s)];
  const rupiah = n => "Rp" + Math.round(n).toLocaleString("id-ID");

  /* ---------- Navbar & dropdown ---------- */
  function nav() {
    const n = $("#nav");
    if (n) addEventListener("scroll", () => n.classList.toggle("scrolled", scrollY > 10), { passive: true });
    $$("[data-dropdown]").forEach(d => {
      $(".dropdown-toggle", d).addEventListener("click", e => { e.stopPropagation(); d.classList.toggle("open"); });
    });
    document.addEventListener("click", () => $$("[data-dropdown].open").forEach(d => d.classList.remove("open")));
    const side = $(".sidebar");
    $$("[data-sidebar-toggle]").forEach(b => b.addEventListener("click", e => { e.stopPropagation(); side?.classList.toggle("open"); }));
    document.addEventListener("click", e => { if (side && !side.contains(e.target)) side.classList.remove("open"); });
  }

  /* ---------- Toast ---------- */
  const ICON = { success: "#i-check", error: "#i-alert", info: "#i-info" };
  function toast(message, type = "info") {
    const box = $("#toasts"); if (!box || !message) return;
    const t = document.createElement("div");
    t.className = `toast ${type}`;
    t.setAttribute("role", type === "error" ? "alert" : "status");
    t.innerHTML = `<span class="ic"><svg><use href="${ICON[type] || ICON.info}"/></svg></span><div class="msg"></div><span class="bar"></span>`;
    $(".msg", t).textContent = message;
    box.appendChild(t);
    const close = () => t.remove();
    t.addEventListener("click", close);
    setTimeout(close, 6000);
  }
  window.gtToast = toast;
  function flashToast() {
    const box = $("#toasts");
    if (box?.dataset.message) toast(box.dataset.message, box.dataset.type || "info");
  }

  /* ---------- Carousel banner halaman utama (geser otomatis) ---------- */
  function heroSlider() {
    const root = $("[data-slider]"); if (!root) return;
    const track = $(".hero-track", root), slides = $$(".hero-card", root), dots = $$("[data-slide-to]", root);
    if (slides.length < 2) return;
    let index = 0, timer = null, startX = null;
    const go = i => {
      index = (i + slides.length) % slides.length;
      track.style.transform = `translateX(-${index * 100}%)`;
      slides.forEach((s, n) => {
        const on = n === index;
        if (s.dataset.on === String(on)) return;
        s.dataset.on = on; s.setAttribute("aria-hidden", on ? "false" : "true");
        $$("a", s).forEach(a => a.tabIndex = on ? 0 : -1);
      });
      dots.forEach((d, n) => d.classList.toggle("active", n === index));
    };
    const stop = () => { clearInterval(timer); timer = null; };
    const DELAY = 4000; /* pindah slide otomatis setiap 4 detik */
    const start = () => { if (!timer) timer = setInterval(() => go(index + 1), DELAY); };
    const restart = () => { stop(); start(); };
    $("[data-slide-prev]", root)?.addEventListener("click", () => { go(index - 1); restart(); });
    $("[data-slide-next]", root)?.addEventListener("click", () => { go(index + 1); restart(); });
    dots.forEach(d => d.addEventListener("click", () => { go(+d.dataset.slideTo); restart(); }));
    root.addEventListener("mouseenter", stop);
    root.addEventListener("mouseleave", start);
    root.addEventListener("focusin", stop);
    root.addEventListener("focusout", start);
    root.addEventListener("touchstart", e => { startX = e.touches[0].clientX; stop(); }, { passive: true });
    root.addEventListener("touchend", e => {
      if (startX !== null) {
        const dx = e.changedTouches[0].clientX - startX;
        if (Math.abs(dx) > 40) go(index + (dx < 0 ? 1 : -1));
      }
      startX = null; start();
    });
    document.addEventListener("visibilitychange", () => document.hidden ? stop() : start());
    go(0); start();
  }

  /* ---------- Format angka statistik ---------- */
  function countUp() {
    $$("[data-count]").forEach(el => {
      const v = parseFloat(el.dataset.count) || 0;
      el.textContent = el.dataset.money !== undefined ? rupiah(v) : v.toLocaleString("id-ID");
    });
  }

  /* ---------- Filter chip (kategori / status) ---------- */
  function chipFilter() {
    $$("[data-filter-group]").forEach(group => {
      const target = $(group.dataset.filterGroup), attr = group.dataset.attr || "category";
      const items = () => $$(`[data-${attr}]`, target);
      const search = $(group.dataset.search || "#__none");
      let current = "";
      const apply = () => {
        const q = (search?.value || "").trim().toLowerCase();
        let shown = 0;
        items().forEach(el => {
          const okCat = !current || el.dataset[attr] === current;
          const okQ = !q || (el.dataset.name || "").includes(q);
          el.classList.toggle("hidden", !(okCat && okQ));
          if (okCat && okQ) shown++;
        });
        const empty = $(group.dataset.empty || "#__none"); if (empty) empty.hidden = shown > 0;
      };
      $$(".chip", group).forEach(ch => ch.addEventListener("click", () => {
        $$(".chip", group).forEach(c => c.classList.remove("active")); ch.classList.add("active");
        current = ch.dataset.value || ""; apply();
      }));
      search?.addEventListener("input", apply);
    });
  }

  /* ---------- Halaman top-up: tab varian, ringkasan ---------- */
  function topup() {
    const form = $("#topupForm"); if (!form) return;
    const tabs = $$("[data-variant-tab]"), groups = $$(".variant-group", form);
    tabs.forEach(t => t.addEventListener("click", () => {
      tabs.forEach(x => x.classList.toggle("active", x === t));
      groups.forEach(g => g.classList.toggle("hidden", t.dataset.variantTab !== "" && g.dataset.variant !== t.dataset.variantTab));
    }));
    const sum = {
      product: $("#sumProduct"), price: $("#sumPrice"), total: $("#sumTotal"),
      player: $("#sumPlayer"), btn: $("#checkoutBtn"), icon: $("#sumIcon")
    };
    const phoneOk = v => /^(\+?62|0)8\d{8,11}$/.test(v.replace(/[\s-]/g, ""));
    const update = () => {
      const checked = $("input[name=productId]:checked", form);
      const pid = $("#playerId").value.trim(), sid = $("#serverId")?.value.trim();
      const phone = $("#contactPhone").value.trim();
      sum.player.textContent = pid ? (sid ? `${pid} (${sid})` : pid) : "—";
      if (checked) {
        const price = +checked.dataset.price;
        sum.product.textContent = checked.dataset.name;
        sum.price.textContent = rupiah(price);
        sum.total.textContent = rupiah(price);
        if (sum.icon) { sum.icon.src = checked.dataset.icon; sum.icon.hidden = false; }
      } else {
        sum.product.textContent = "—"; sum.price.textContent = "—"; sum.total.textContent = "Rp0";
        if (sum.icon) sum.icon.hidden = true;
      }
      sum.btn.disabled = !(checked && pid.length >= 3 && phoneOk(phone));
    };
    form.addEventListener("change", update);
    form.addEventListener("input", update);
    const pre = $("input[name=productId]:checked", form);
    if (pre) { const g = pre.closest(".variant-group"); $(`[data-variant-tab="${g?.dataset.variant}"]`)?.click(); }
    update();
    form.addEventListener("submit", e => {
      const pid = $("#playerId"), phone = $("#contactPhone");
      if (pid.value.trim().length < 3) { e.preventDefault(); pid.classList.add("is-invalid"); pid.focus(); toast("Player ID minimal 3 karakter.", "error"); return; }
      if (!phoneOk(phone.value.trim())) { e.preventDefault(); phone.classList.add("is-invalid"); phone.focus(); toast("Nomor WhatsApp belum benar, contoh 081234567890.", "error"); }
    });
  }

  /* ---------- Pembayaran: pilih metode & kanal ---------- */
  function payment() {
    const form = $("#payForm"); if (!form) return;
    const tabs = $$(".pay-tab", form), groups = $$("[data-channels]", form), method = $("#method");
    const phoneBox = $("#phoneBox"), btn = $("#payBtn");
    const refresh = () => {
      const m = method.value;
      const ch = $("input[name=channel]:checked", form);
      phoneBox.hidden = m !== "EWALLET";
      btn.disabled = !(m === "QRIS" || ch);
    };
    const select = t => {
      tabs.forEach(x => x.classList.toggle("active", x === t));
      method.value = t.dataset.method;
      groups.forEach(g => {
        const on = g.dataset.channels === t.dataset.method;
        g.hidden = !on;
        $$("input[name=channel]", g).forEach(i => { i.disabled = !on; if (!on) i.checked = false; });
      });
      if (method.value === "QRIS") { const q = $("[data-channels=QRIS] input", form); if (q) q.checked = true; }
      refresh();
    };
    tabs.forEach(t => t.addEventListener("click", () => select(t)));
    form.addEventListener("change", refresh);
    select(tabs.find(t => t.dataset.method === method.value) || tabs[0]);
    form.addEventListener("submit", e => {
      if (method.value !== "QRIS" && !$("input[name=channel]:checked", form)) { e.preventDefault(); toast("Pilih kanal pembayaran dulu.", "error"); }
    });
  }

  /* ---------- Unggah bukti pembayaran: pratinjau ---------- */
  function proofUpload() {
    const input = $("#proof"); if (!input) return;
    const img = $("#proofPreview"), empty = $("#proofEmpty"), btn = $("#proofBtn");
    input.addEventListener("change", () => {
      const f = input.files[0];
      if (!f) { img.hidden = true; empty.hidden = false; btn.disabled = true; return; }
      if (f.size > 5 * 1024 * 1024) { toast("Ukuran file maksimal 5 MB.", "error"); input.value = ""; btn.disabled = true; return; }
      img.src = URL.createObjectURL(f); img.hidden = false; empty.hidden = true; btn.disabled = false;
    });
  }

  /* ---------- Timeline status pesanan ---------- */
  function timeline() {
    const fill = $(".timeline .fill"); if (!fill) return;
    fill.style.width = fill.dataset.width;
  }
  /* ---------- Utilitas kecil ---------- */
  function misc() {
    $$("[data-copy]").forEach(b => b.addEventListener("click", async () => {
      try { await navigator.clipboard.writeText(b.dataset.copy); toast("Disalin: " + b.dataset.copy, "success"); }
      catch { toast("Gagal menyalin", "error"); }
    }));
    $$("form[data-confirm]").forEach(f => f.addEventListener("submit", e => { if (!confirm(f.dataset.confirm)) e.preventDefault(); }));
    $$(".toggle-pass").forEach(b => b.addEventListener("click", () => {
      const i = b.parentElement.querySelector("input"); i.type = i.type === "password" ? "text" : "password";
    }));
    const pw = $("[data-strength]");
    if (pw) {
      const bars = $$(".strength i"), colors = ["#f0574d", "#e0a526", "#4c9aff", "#3fb968"];
      pw.addEventListener("input", () => {
        const v = pw.value; let s = 0;
        if (v.length >= 8) s++; if (/\d/.test(v) && /[a-z]/i.test(v)) s++; if (/[A-Z]/.test(v) && /[a-z]/.test(v)) s++; if (/[^A-Za-z0-9]/.test(v) || v.length >= 12) s++;
        bars.forEach((b, i) => b.style.background = i < s ? colors[s - 1] : "");
      });
    }
    $$("[data-image-input]").forEach(inp => inp.addEventListener("change", () => {
      const f = inp.files[0]; if (!f) return;
      if (f.size > 2 * 1024 * 1024) { toast("Ukuran gambar maksimal 2 MB.", "error"); inp.value = ""; return; }
      const url = URL.createObjectURL(f);
      inp.dataset.imageInput.split(",").forEach(sel => { const img = $(sel); if (img) img.src = url; });
    }));
    $$("[data-preview-text]").forEach(inp => inp.addEventListener("input", () => {
      const t = $(inp.dataset.previewText); if (t) t.textContent = inp.value || "Nama game";
    }));
    $$("[data-href]").forEach(el => el.addEventListener("click", e => { if (!e.target.closest("a,button,form")) location.href = el.dataset.href; }));
    $$("[data-autosubmit]").forEach(el => el.addEventListener("change", () => el.form.submit()));
    $$(".saved-id").forEach(b => b.addEventListener("click", () => {
      $("#playerId").value = b.dataset.player; if ($("#serverId")) $("#serverId").value = b.dataset.server; $("#nickname").value = b.dataset.nick;
      $$(".saved-id").forEach(x => x.classList.toggle("active", x === b));
      $("#playerId").dispatchEvent(new Event("input", { bubbles: true }));
    }));
    $$(".role-option").forEach(opt => $("input", opt).addEventListener("change", () => {
      $$(".role-option").forEach(o => o.classList.toggle("active", $("input", o).checked));
    }));
    $$(".bar-row .fill").forEach(f => f.style.width = f.dataset.width);
  }

  /* ---------- Grafik admin (SVG murni) ---------- */
  function charts() {
    const lc = $("#revenueChart");
    if (lc) {
      const data = JSON.parse(lc.dataset.series), W = 700, H = 260, P = { l: 56, r: 16, t: 16, b: 32 };
      const max = Math.max(...data.map(d => d.v), 1) * 1.15;
      const x = i => P.l + i * (W - P.l - P.r) / Math.max(1, data.length - 1);
      const y = v => H - P.b - v / max * (H - P.t - P.b);
      const pts = data.map((d, i) => [x(i), y(d.v)]);
      const path = pts.map((p, i) => {
        if (!i) return `M${p[0]},${p[1]}`;
        const [px, py] = pts[i - 1], cx = (px + p[0]) / 2;
        return `C${cx},${py} ${cx},${p[1]} ${p[0]},${p[1]}`;
      }).join(" ");
      let grid = "";
      for (let k = 0; k <= 4; k++) {
        const v = max / 4 * k, yy = y(v);
        grid += `<line class="gridline" x1="${P.l}" x2="${W - P.r}" y1="${yy}" y2="${yy}"/><text class="axis" x="${P.l - 8}" y="${yy + 4}" text-anchor="end">${v >= 1e6 ? (v / 1e6).toFixed(1) + "jt" : Math.round(v / 1e3) + "rb"}</text>`;
      }
      const labels = data.map((d, i) => i % 2 === 0 ? `<text class="axis" x="${x(i)}" y="${H - 8}" text-anchor="middle">${d.l}</text>` : "").join("");
      const dots = pts.map((p, i) => `<circle class="pt" cx="${p[0]}" cy="${p[1]}" r="4"><title>${data[i].l}: ${rupiah(data[i].v)}</title></circle>`).join("");
      lc.innerHTML = `${grid}<path class="area" d="${path} L${x(data.length - 1)},${H - P.b} L${x(0)},${H - P.b}Z"/><path class="line" d="${path}"/>${dots}${labels}`;
      lc.setAttribute("viewBox", `0 0 ${W} ${H}`);
    }
    const dn = $("#statusDonut");
    if (dn) {
      const data = JSON.parse(dn.dataset.series), total = data.reduce((a, d) => a + d.v, 0) || 1, C = 2 * Math.PI * 60;
      let off = 0, html = `<circle cx="80" cy="80" r="60" stroke="#ecebf5"/>`;
      data.forEach(d => {
        const len = d.v / total * C;
        html += `<circle cx="80" cy="80" r="60" stroke="${d.c}" stroke-dasharray="${len} ${C}" stroke-dashoffset="${-off}" transform="rotate(-90 80 80)"><title>${d.l}: ${d.v}</title></circle>`;
        off += len;
      });
      html += `<text x="80" y="76" text-anchor="middle" fill="#1d1a36" font-size="24" font-weight="700">${total}</text><text x="80" y="98" text-anchor="middle" fill="#8d8aa3" font-size="12">pesanan</text>`;
      dn.innerHTML = html;
    }
  }

  /* ---------- Kalkulator win rate ---------- */
  function calculator() {
    const f = $("#wrForm"); if (!f) return;
    const out = $("#wrOut"), note = $("#wrNote"), arc = $("#wrArc");
    const calc = () => {
      const total = +f.total.value, wr = +f.wr.value, target = +f.target.value;
      $("#wrVal").textContent = wr.toFixed(1) + "%"; $("#targetVal").textContent = target.toFixed(1) + "%";
      if (!total || total < 1) { out.textContent = "—"; note.textContent = "Isi total pertandingan."; return; }
      const wins = total * wr / 100;
      if (target >= 100) { out.textContent = "∞"; note.textContent = "Target 100% tidak mungkin dicapai."; return; }
      if (target <= wr) { out.textContent = "0"; note.textContent = "Win rate kamu sudah mencapai target."; }
      else {
        const need = Math.ceil((target * total - 100 * wins) / (100 - target));
        out.textContent = need.toLocaleString("id-ID");
        note.textContent = `Kamu butuh ${need.toLocaleString("id-ID")} kemenangan beruntun tanpa kalah untuk mencapai ${target.toFixed(1)}%.`;
      }
      if (arc) { const L = 251; arc.style.strokeDashoffset = L - L * Math.min(wr, 100) / 100; }
    };
    f.addEventListener("input", calc); calc();
  }

  document.addEventListener("DOMContentLoaded", () => {
    [nav, flashToast, heroSlider, countUp, chipFilter, topup, payment, timeline, misc, charts, calculator, proofUpload]
      .forEach(fn => { try { fn(); } catch (e) { console.error(fn.name, e); } });
  });
})();

/* ---------- Versi statis: form diarahkan ke halaman HTML ---------- */
document.addEventListener("DOMContentLoaded", () => {
  document.querySelectorAll("form").forEach(f => {
    f.method = "get";
    const email = f.querySelector("#email");
    if (f.getAttribute("action") === "login.html" && email && !f.querySelector("#fullName")) {
      f.addEventListener("submit", e => {
        e.preventDefault();
        location.href = /admin/i.test(email.value) ? "admin.html" : "transactions.html";
      });
    }
  });
});
