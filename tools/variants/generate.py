import colorsys,os
from PIL import Image
SKIN={'959b9b','8e9393','848989','686e6e','525858','737979','95a0a0','939999','888e8e','909696','8a9090','898e8e','787d7d','6a6e6e'}
TRIM={'62240f','943616','c2461d','ff5d27'}
SKINS={'grey':None,'pale':(0.10,0.10,1.10),'dusk':(0.55,0.10,0.80)}
CFG={
 'raider':({'1a2310','283618','394b26','465a2f'},{'green':None,'crimson':(0.0,0.5,1.0),'ochre':(0.09,0.55,1.25),'navy':(0.62,0.45,1.05),'ash':(0.08,0.08,1.15)}),
 'strawlurker':({'1a2310','283618','394b26','465a2f'},{'green':None,'crimson':(0.0,0.5,1.0),'ochre':(0.09,0.55,1.25),'navy':(0.62,0.45,1.05),'ash':(0.08,0.08,1.15)}),
 'cinderraider':({'463d3b','3e3634','38312f','272221','2e2827'},{'charcoal':None,'rust':(0.03,0.35,1.1),'slate':(0.58,0.18,1.05),'mender_white':(0.12,0.12,3.4,(0.13,0.75,1.1)),'mender_green':(0.36,0.32,1.7,(0.13,0.75,1.1))}),
 'harrower':({'896f55','7b644d','695541','9e8062','9b7e61','b49270','614b34','4c3833','5c423a','3d2d29','231814'},{'brown':None,'moss':(0.22,0.2,0.85),'wine':(0.97,0.3,0.95),'slate':(0.58,0.12,1.0)}),
}
ROOT=os.path.dirname(os.path.abspath(__file__))
OUT=os.path.join(ROOT,'..','..','common/src/main/resources/assets/harvestfall/textures/entity')
hx=lambda v:'%02x%02x%02x'%v[:3]
for name,(cloth,cloths) in CFG.items():
  img=Image.open(os.path.join(ROOT,'templates',name+'.png')).convert('RGBA');os.makedirs(os.path.join(OUT,name),exist_ok=True)
  for cn,cs in cloths.items():
    for sn,ss in SKINS.items():
      o=img.copy();p=o.load()
      for y in range(o.height):
        for x in range(o.width):
          v=p[x,y];k=hx(v)
          if not v[3]:continue
          h,l,s=colorsys.rgb_to_hls(*[c/255 for c in v[:3]])
          if k in cloth and cs:h,s,l=cs[0],cs[1],min(0.9,l*cs[2])
          elif k in TRIM and cs and len(cs)>3:h,s,l=cs[3][0],cs[3][1],min(0.9,l*cs[3][2])
          elif k in SKIN and ss:h,s,l=ss[0],ss[1],min(1,l*ss[2])
          else:continue
          r,g,b=colorsys.hls_to_rgb(h,l,s);p[x,y]=(round(r*255),round(g*255),round(b*255),v[3])
      o.save(os.path.join(OUT,name,f'{cn}_{sn}.png'))
eyes=Image.new('RGBA',(64,64))
for x in (10,13):eyes.putpixel((x,14),(255,255,255,255))
eyes.save(os.path.join(OUT,'eyes.png'))
golem=Image.open(os.path.join(OUT,'harvester.png')).convert('RGBA')
glow=Image.new('RGBA',golem.size)
for x,y in ((105,39),(106,39),(109,39),(110,39)):glow.putpixel((x,y),golem.getpixel((x,y)))
glow.save(os.path.join(OUT,'harvester_eyes.png'))
