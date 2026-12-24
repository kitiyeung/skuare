"""Writes the strings each run needs, from the app's own resources: configs.py <group> <out.json>"""
import json, sys, xml.etree.ElementTree as ET
RES = 'composeApp/src/commonMain/composeResources/'
RUNS = {  # name: AppleLanguages, AppleLocale, resource folder, extra launch arguments
	'en-us': ('en-US', 'en_US', 'values', []),
	'en-gb': ('en-GB', 'en_GB', 'values', []),
	'en-large': ('en-US', 'en_US', 'values', ['-UIPreferredContentSizeCategoryName', 'UICTContentSizeCategoryAccessibilityL']),
	'de': ('de-DE', 'de_DE', 'values-de', []),
	'pt-br': ('pt-BR', 'pt_BR', 'values-pt-rBR', []),
	'zh-hant-hk': ('zh-Hant-HK', 'zh_HK', 'values-zh-rHK', []),
	'zh-hant-tw': ('zh-Hant-TW', 'zh_TW', 'values-zh-rTW', []),
	'zh-hans-cn': ('zh-Hans-CN', 'zh_CN', 'values-zh-rCN', []),
	'yue': ('yue-Hant-HK', 'yue_HK', 'values-yue', []),
	'id': ('id-ID', 'id_ID', 'values-id', []),
	'th': ('th-TH', 'th_TH', 'values-th', []),
	'nb': ('nb-NO', 'nb_NO', 'values-nb', []),
}
def strings(folder):
	root = ET.parse(f'{RES}{folder}/strings.xml').getroot()
	return {s.get('name'): ''.join(s.itertext()) for s in root.findall('string')}
out = []
for name in sys.argv[1].split():
	lang, locale, folder, extra = RUNS[name]
	out.append({'name': name, 'args': ['-AppleLanguages', f'({lang})', '-AppleLocale', locale, *extra], 'strings': {**strings('values'), **strings(folder)}})
json.dump(out, open(sys.argv[2], 'w'), ensure_ascii=False)
