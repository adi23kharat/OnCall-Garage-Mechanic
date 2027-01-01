import { useEffect, useRef } from 'react';
import L from 'leaflet';

const DEFAULT_MAP_CENTER = { lat: 18.5215, lon: 73.8465 };

function createPinIcon(color, label) {
  return L.divIcon({
    className: 'custom-map-pin',
    html: `<div style="
      display:inline-flex;align-items:center;gap:6px;width:max-content;
      background:#0f172a;color:#ffffff;font-weight:700;font-size:12px;line-height:1.2;
      padding:5px 10px;border-radius:999px;border:2px solid ${color};
      box-shadow:0 3px 10px rgba(0,0,0,0.45);white-space:nowrap;
      transform:translate(-50%,-50%);
    "><span style="width:8px;height:8px;border-radius:50%;background:${color};flex-shrink:0;"></span><span>${label}</span></div>`,
    iconSize: [0, 0],
    iconAnchor: [0, 0],
  });
}

export default function LiveMap({
  center,
  customerLocation,
  garages = [],
  selectedGarageId,
  mechanicLocation,
  mechanicName,
  onMapClick,
  mapClickHint,
}) {
  const containerRef = useRef(null);
  const mapRef = useRef(null);
  const layerGroupRef = useRef(null);
  const onClickRef = useRef(onMapClick);

  onClickRef.current = onMapClick;

  useEffect(() => {
    if (!containerRef.current || mapRef.current) return;

    const initialCenter = center || DEFAULT_MAP_CENTER;
    const map = L.map(containerRef.current).setView([initialCenter.lat, initialCenter.lon], 13);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap contributors',
      maxZoom: 19,
    }).addTo(map);

    const group = L.layerGroup().addTo(map);
    map.on('click', (e) => {
      if (onClickRef.current) {
        onClickRef.current({
          lat: Number(e.latlng.lat.toFixed(6)),
          lon: Number(e.latlng.lng.toFixed(6)),
        });
      }
    });

    mapRef.current = map;
    layerGroupRef.current = group;

    return () => {
      map.remove();
      mapRef.current = null;
    };
  }, []);

  useEffect(() => {
    if (!mapRef.current || !center) return;
    mapRef.current.panTo([center.lat, center.lon], { animate: true });
  }, [center?.lat, center?.lon]);

  useEffect(() => {
    const group = layerGroupRef.current;
    if (!group) return;
    group.clearLayers();

    garages.forEach((g) => {
      const isSelected = g.id === selectedGarageId;
      const marker = L.marker([g.latitude, g.longitude], {
        icon: createPinIcon(isSelected ? '#2563eb' : '#d97706', `Garage: ${g.name}`),
      });
      marker.bindPopup(
        `<strong>${g.name}</strong><br/>${g.address}<br/>Phone: ${g.phone}${
          g.distanceKm != null ? `<br/>Distance: ${g.distanceKm} km` : ''
        }`
      );
      marker.addTo(group);
    });

    if (customerLocation) {
      const custMarker = L.marker([customerLocation.lat, customerLocation.lon], {
        icon: createPinIcon('#ef4444', 'Customer Breakdown'),
      });
      custMarker.bindPopup(
        `<strong>Customer Location</strong><br/>${customerLocation.lat}, ${customerLocation.lon}`
      );
      custMarker.addTo(group);
    }

    if (mechanicLocation) {
      const mechMarker = L.marker([mechanicLocation.lat, mechanicLocation.lon], {
        icon: createPinIcon('#10b981', `Mechanic: ${mechanicName || 'Live'}`),
      });
      mechMarker.bindPopup(
        `<strong>Mechanic Live GPS</strong><br/>${mechanicName || 'Assigned Mechanic'}<br/>${mechanicLocation.lat}, ${mechanicLocation.lon}`
      );
      mechMarker.addTo(group);

      if (customerLocation) {
        L.polyline(
          [
            [mechanicLocation.lat, mechanicLocation.lon],
            [customerLocation.lat, customerLocation.lon],
          ],
          { color: '#10b981', weight: 3, dashArray: '8, 8' }
        ).addTo(group);
      }
    }
  }, [customerLocation, garages, selectedGarageId, mechanicLocation, mechanicName]);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '10px', flex: 1 }}>
      <div className="map-legend">
        <div className="legend-items">
          <span>
            <span className="legend-dot" style={{ background: '#ef4444' }} />
            Customer
          </span>
          <span>
            <span className="legend-dot" style={{ background: '#d97706' }} />
            Nearby Garages
          </span>
          <span>
            <span className="legend-dot" style={{ background: '#10b981' }} />
            Mechanic Live GPS
          </span>
        </div>
        <span className="muted">{mapClickHint}</span>
      </div>
      <div ref={containerRef} className="map-wrapper" />
    </div>
  );
}
