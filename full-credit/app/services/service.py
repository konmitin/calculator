import javaproperties

class Service:
    def load_props(self):
        with open('./app/properties.properties', 'r', encoding='latin-1') as fp:
            return javaproperties.load(fp)