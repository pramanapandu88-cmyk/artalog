(() => {
  const routeCache = new Map();
  const maxCacheEntries = 100;

  function decodePolyline(encoded, precision = 6) {
    const coordinates = [];
    let index = 0;
    let latitude = 0;
    let longitude = 0;
    const factor = 10 ** precision;

    while (index < encoded.length) {
      let result = 0;
      let shift = 0;
      let byte;
      do {
        byte = encoded.charCodeAt(index++) - 63;
        result |= (byte & 0x1f) << shift;
        shift += 5;
      } while (byte >= 0x20 && index < encoded.length);
      latitude += result & 1 ? ~(result >> 1) : result >> 1;

      result = 0;
      shift = 0;
      do {
        byte = encoded.charCodeAt(index++) - 63;
        result |= (byte & 0x1f) << shift;
        shift += 5;
      } while (byte >= 0x20 && index < encoded.length);
      longitude += result & 1 ? ~(result >> 1) : result >> 1;
      coordinates.push([latitude / factor, longitude / factor]);
    }

    return coordinates;
  }

  async function getTruckRouteGeometry(points) {
    const locations = (Array.isArray(points) ? points : [])
      .filter((point) => Array.isArray(point) && point.length >= 2
        && Number.isFinite(Number(point[0])) && Number.isFinite(Number(point[1])))
      .map((point) => [Number(point[0]), Number(point[1])]);
    if (locations.length < 2 || locations.length > 50) return [];

    const cacheKey = locations.map((point) => point.map((coordinate) => coordinate.toFixed(5)).join(",")).join(";");
    if (routeCache.has(cacheKey)) return routeCache.get(cacheKey);

    const request = (async () => {
      const controller = new AbortController();
      const timeout = setTimeout(() => controller.abort(), 20000);
      try {
        const query = encodeURIComponent(JSON.stringify({
          locations: locations.map(([lat, lon]) => ({ lat, lon })),
          costing: "truck",
          units: "kilometers"
        }));
        const response = await fetch(`https://valhalla1.openstreetmap.de/route?json=${query}`, {
          signal: controller.signal
        });
        if (!response.ok) throw new Error(`Routing service returned ${response.status}`);

        const data = await response.json();
        const legs = data.trip && Array.isArray(data.trip.legs) ? data.trip.legs : [];
        const geometry = [];
        legs.forEach((leg) => {
          if (typeof leg.shape !== "string") return;
          const legPoints = decodePolyline(leg.shape);
          geometry.push(...(geometry.length ? legPoints.slice(1) : legPoints));
        });
        if (geometry.length < 2) throw new Error(data.status_message || "No truck route returned");

        if (routeCache.size >= maxCacheEntries) routeCache.delete(routeCache.keys().next().value);
        return geometry;
      } finally {
        clearTimeout(timeout);
      }
    })();

    routeCache.set(cacheKey, request);
    try {
      const geometry = await request;
      routeCache.set(cacheKey, geometry);
      return geometry;
    } catch (error) {
      routeCache.delete(cacheKey);
      throw error;
    }
  }

  window.getTruckRouteGeometry = getTruckRouteGeometry;
  window.createRoutePointIcon = (number, type) => {
    const color = type === "muat" ? "#2563eb" : type === "tujuan" ? "#0f172a" : "#e97816";
    return window.L.divIcon({
      className: "route-point-marker",
      html: `<span title="Titik rute ${number}" style="display:flex;width:30px;height:30px;align-items:center;justify-content:center;border:2px solid #fff;border-radius:50%;background:${color};box-shadow:0 2px 6px #0005;color:#fff;font-size:12px;font-weight:800">${number}</span>`,
      iconSize: [30, 30],
      iconAnchor: [15, 15]
    });
  };
})();
