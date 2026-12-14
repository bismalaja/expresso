[out:json][timeout:180];
rel["route"~"^(bus|trolleybus|train)$"](41.27,19.40,41.42,19.90)->.r;
.r out geom;
node(r.r);
out body;
